// The JNI side of TagLibNative.kt: reads one file's tags and audio properties
// with TagLib 2.x, the C++ library the desktop's TagLibSharp is ported from.
// Strings cross as UTF-8 byte arrays (not jstring), so names with characters
// outside the BMP survive: JNI's NewStringUTF wants modified UTF-8.

#include "tagcommon.h"

#include <fileref.h>
#include <tvariant.h>
#include <audioproperties.h>
#include <id3v2header.h>
#include <flacproperties.h>
#include <mp4properties.h>
#include <dsfproperties.h>
#include <dsdiffproperties.h>
#include <apeproperties.h>
#include <wavpackproperties.h>
#include <wavproperties.h>
#include <aiffproperties.h>
#include <trueaudioproperties.h>
#include <shortenproperties.h>
#include <synchronizedlyricsframe.h>

#include <cstdio>
#include <vector>

namespace {

using tagcommon::pathOf;
using tagcommon::bytes;
using tagcommon::put;
using tagcommon::first;
using tagcommon::id3v2Of;
using tagcommon::canOpen;

// Slots of the array read() returns; TagLibNative.kt names the same ones.
enum Slot {
    STATUS, TITLE, ARTIST, ALBUM_ARTIST, ALBUM,
    TRACK, TRACK_TOTAL, DISC, DISC_TOTAL, YEAR, DATE,
    LENGTH_MS, SAMPLE_RATE, BITRATE, BITS_PER_SAMPLE, IS_ALAC,
    SLOT_COUNT
};

// STATUS values.
const char *const kRead = "read";
const char *const kUnparsed = "unparsed";   // opens, but TagLib can't make sense of it
const char *const kUnopened = "unopened";   // can't be opened: card gone, or no access

int bitsPerSample(TagLib::AudioProperties *p) {
    if (auto *x = dynamic_cast<TagLib::FLAC::Properties *>(p)) return x->bitsPerSample();
    if (auto *x = dynamic_cast<TagLib::MP4::Properties *>(p)) return x->bitsPerSample();
    if (auto *x = dynamic_cast<TagLib::DSF::Properties *>(p)) return x->bitsPerSample();
    if (auto *x = dynamic_cast<TagLib::DSDIFF::Properties *>(p)) return x->bitsPerSample();
    if (auto *x = dynamic_cast<TagLib::APE::Properties *>(p)) return x->bitsPerSample();
    if (auto *x = dynamic_cast<TagLib::WavPack::Properties *>(p)) return x->bitsPerSample();
    if (auto *x = dynamic_cast<TagLib::RIFF::WAV::Properties *>(p)) return x->bitsPerSample();
    if (auto *x = dynamic_cast<TagLib::RIFF::AIFF::Properties *>(p)) return x->bitsPerSample();
    if (auto *x = dynamic_cast<TagLib::TrueAudio::Properties *>(p)) return x->bitsPerSample();
    if (auto *x = dynamic_cast<TagLib::Shorten::Properties *>(p)) return x->bitsPerSample();
    return 0;
}

}  // namespace

static jobjectArray readTags(JNIEnv *env, jbyteArray pathUtf8) {
    jclass byteArrayClass = env->FindClass("[B");
    jobjectArray out = env->NewObjectArray(SLOT_COUNT, byteArrayClass, nullptr);
    if (out == nullptr)
        return nullptr;  // OutOfMemoryError pending: Java throws it
    const std::string path = pathOf(env, pathUtf8);

    if (!canOpen(path)) {
        put(env, out, STATUS, kUnopened);
        return out;
    }

    TagLib::FileRef ref(path.c_str(), true, TagLib::AudioProperties::Average);
    TagLib::File *file = ref.file();
    if (ref.isNull() || file == nullptr || !file->isValid()) {
        put(env, out, STATUS, kUnparsed);
        return out;
    }

    put(env, out, STATUS, kRead);
    const TagLib::PropertyMap map = file->properties();

    put(env, out, TITLE, first(map, "TITLE"));
    std::string artist = first(map, "ARTIST");
    if (artist.empty())
        artist = first(map, "ALBUMARTIST");
    put(env, out, ARTIST, artist);
    put(env, out, ALBUM_ARTIST, first(map, "ALBUMARTIST"));
    put(env, out, ALBUM, first(map, "ALBUM"));

    // "3/12" or "3"; Kotlin splits it and falls back to the *TOTAL fields.
    put(env, out, TRACK, first(map, "TRACKNUMBER"));
    std::string trackTotal = first(map, "TRACKTOTAL");
    if (trackTotal.empty()) trackTotal = first(map, "TOTALTRACKS");
    put(env, out, TRACK_TOTAL, trackTotal);
    put(env, out, DISC, first(map, "DISCNUMBER"));
    std::string discTotal = first(map, "DISCTOTAL");
    if (discTotal.empty()) discTotal = first(map, "TOTALDISCS");
    put(env, out, DISC_TOTAL, discTotal);

    if (TagLib::Tag *tag = file->tag())
        put(env, out, YEAR, static_cast<long long>(tag->year()));

    // The desktop's TagReader.ReadDate: only ID3v2.4 stores a date whole; from
    // v2.3, TYER and TDAT merge with day and month swapped, so its date is not used.
    TagLib::ID3v2::Tag *id3 = id3v2Of(file);
    const bool oldId3 = id3 != nullptr && !id3->isEmpty() && id3->header()->majorVersion() < 4;
    if (!oldId3)
        put(env, out, DATE, first(map, "DATE"));

    if (TagLib::AudioProperties *props = file->audioProperties()) {
        put(env, out, LENGTH_MS, static_cast<long long>(props->lengthInMilliseconds()));
        put(env, out, SAMPLE_RATE, static_cast<long long>(props->sampleRate()));
        put(env, out, BITRATE, static_cast<long long>(props->bitrate()));
        put(env, out, BITS_PER_SAMPLE, static_cast<long long>(bitsPerSample(props)));
        if (auto *mp4 = dynamic_cast<TagLib::MP4::Properties *>(props))
            if (mp4->codec() == TagLib::MP4::Properties::ALAC)
                put(env, out, IS_ALAC, "1");
    }

    return out;
}

// The lyrics the song's tags hold (spec 5.5), each as UTF-8, timed ones first:
// an ID3v2 SYLT frame timed in milliseconds, written out as LRC lines
// ("[01:02.345]text"); then LYRICS (ID3v2 USLT, Vorbis, MP4, APE, ASF, as TagLib
// names them), any "LYRICS:<description>", SYNCEDLYRICS and UNSYNCEDLYRICS, as
// they are (often LRC too). Empty when there are none; null when the file can't
// be read. Kotlin picks timed over plain (core `Lrc.pick`).
static jobjectArray readLyrics(JNIEnv *env, jbyteArray pathUtf8) {
    const std::string path = pathOf(env, pathUtf8);
    if (!canOpen(path))
        return nullptr;

    TagLib::FileRef ref(path.c_str(), false);
    TagLib::File *file = ref.file();
    if (ref.isNull() || file == nullptr || !file->isValid())
        return nullptr;

    std::vector<std::string> texts;
    if (TagLib::ID3v2::Tag *id3 = id3v2Of(file)) {
        for (TagLib::ID3v2::Frame *frame : id3->frameList("SYLT")) {
            auto *sylt = dynamic_cast<TagLib::ID3v2::SynchronizedLyricsFrame *>(frame);
            if (sylt == nullptr || sylt->timestampFormat() != TagLib::ID3v2::SynchronizedLyricsFrame::AbsoluteMilliseconds)
                continue;
            const auto kind = sylt->type();
            if (kind != TagLib::ID3v2::SynchronizedLyricsFrame::Lyrics && kind != TagLib::ID3v2::SynchronizedLyricsFrame::Other)
                continue;
            std::string lrc;
            for (const auto &item : sylt->synchedText()) {
                std::string text = item.text.stripWhiteSpace().to8Bit(true);
                for (char &c : text)
                    if (c == '\n' || c == '\r') c = ' ';
                const unsigned int ms = item.time;
                char stamp[32];
                std::snprintf(stamp, sizeof stamp, "[%02u:%02u.%03u]", ms / 60000, (ms / 1000) % 60, ms % 1000);
                lrc += stamp;
                lrc += text;
                lrc += '\n';
            }
            if (!lrc.empty()) {
                texts.push_back(lrc);
                break;
            }
        }
    }

    const TagLib::PropertyMap map = file->properties();
    auto add = [&](const TagLib::StringList &values) {
        for (const auto &value : values) {
            std::string text = value.to8Bit(true);
            if (!text.empty()) texts.push_back(text);
        }
    };
    if (auto it = map.find("LYRICS"); it != map.end()) add(it->second);
    for (const auto &[key, values] : map)
        if (key.startsWith("LYRICS:")) add(values);
    if (auto it = map.find("SYNCEDLYRICS"); it != map.end()) add(it->second);
    if (auto it = map.find("UNSYNCEDLYRICS"); it != map.end()) add(it->second);

    jclass byteArrayClass = env->FindClass("[B");
    jobjectArray out = env->NewObjectArray(static_cast<jsize>(texts.size()), byteArrayClass, nullptr);
    if (out == nullptr)
        return nullptr;
    for (size_t i = 0; i < texts.size(); i++) {
        jbyteArray b = bytes(env, texts[i].data(), texts[i].size());
        env->SetObjectArrayElement(out, static_cast<jsize>(i), b);
        env->DeleteLocalRef(b);
    }
    return out;
}

// Every embedded picture as [type, data, type, data, ...], type being TagLib's
// picture type name ("Front Cover", ...). Null when the file can't be read.
static jobjectArray readPictures(JNIEnv *env, jbyteArray pathUtf8) {
    const std::string path = pathOf(env, pathUtf8);
    if (!canOpen(path))
        return nullptr;

    TagLib::FileRef ref(path.c_str(), false);
    if (ref.isNull() || ref.file() == nullptr || !ref.file()->isValid())
        return nullptr;

    const TagLib::List<TagLib::VariantMap> pictures = ref.file()->complexProperties("PICTURE");
    jclass byteArrayClass = env->FindClass("[B");
    jobjectArray out = env->NewObjectArray(static_cast<jsize>(pictures.size() * 2), byteArrayClass, nullptr);
    if (out == nullptr)
        return nullptr;

    jsize i = 0;
    for (const auto &picture : pictures) {
        const std::string type = picture.value("pictureType").toString().to8Bit(true);
        const TagLib::ByteVector data = picture.value("data").toByteVector();
        jbyteArray t = bytes(env, type.data(), type.size());
        jbyteArray d = bytes(env, data.data(), data.size());
        env->SetObjectArrayElement(out, i++, t);
        env->SetObjectArrayElement(out, i++, d);
        env->DeleteLocalRef(t);
        env->DeleteLocalRef(d);
    }
    return out;
}

// The entry points (2026-12-10). A C++ exception thrown inside TagLib or the standard
// library (a malformed tag asking for a huge allocation, say) must not cross into Java:
// it would end the app mid-scan, and the next start would read the same file again.
// The song reads as unparsed (no tags, as for any file TagLib can't make sense of), and
// its lyrics and pictures as unreadable; the edit side does the same (tagedit_jni.cpp).

extern "C" JNIEXPORT jobjectArray JNICALL
Java_com_mpaulrenlund_audiofool_library_TagLibNative_read(JNIEnv *env, jobject, jbyteArray pathUtf8) {
    try {
        return readTags(env, pathUtf8);
    } catch (...) {
        if (env->ExceptionCheck())
            return nullptr;
        jobjectArray out = env->NewObjectArray(SLOT_COUNT, env->FindClass("[B"), nullptr);
        if (out != nullptr)
            put(env, out, STATUS, kUnparsed);
        return out;
    }
}

extern "C" JNIEXPORT jobjectArray JNICALL
Java_com_mpaulrenlund_audiofool_library_TagLibNative_lyrics(JNIEnv *env, jobject, jbyteArray pathUtf8) {
    try {
        return readLyrics(env, pathUtf8);
    } catch (...) {
        return nullptr;
    }
}

extern "C" JNIEXPORT jobjectArray JNICALL
Java_com_mpaulrenlund_audiofool_library_TagLibNative_pictures(JNIEnv *env, jobject, jbyteArray pathUtf8) {
    try {
        return readPictures(env, pathUtf8);
    } catch (...) {
        return nullptr;
    }
}
