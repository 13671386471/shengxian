# -*- coding: utf-8 -*-
"""截图 + 中文语音 + ffmpeg 合成讲解视频"""
import json, os, subprocess, wave, concurrent.futures, sys, time, shutil

BASE = "/tmp/demo_frames"
FF = subprocess.check_output([sys.executable, "-c", "import imageio_ffmpeg;print(imageio_ffmpeg.get_ffmpeg_exe())"], text=True).strip()
CH = "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"
F = json.load(open(BASE + "/frames.json", encoding="utf-8"))
N = len(F)
OUT = "/Users/liqiankun/WorkBuddy/2026-12-27-02-26-40/shengxian/docs/demo/产品功能演示.mp4"
SIL = 0.55

def run(cmd, timeout=300):
    return subprocess.run(cmd, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, timeout=timeout)

# ---------- 1. TTS ----------
def tts(i):
    aiff = f"{BASE}/a/{i:03d}.aiff"
    wav = f"{BASE}/w/{i:03d}.wav"
    txt = f"{BASE}/t/{i:03d}.txt"
    if os.path.exists(wav) and wave.open(wav).getnframes() > 1000:
        return i
    subprocess.run(["say", "-v", "Ting-Ting", "-r", "260", "-o", aiff, "-f", txt],
                   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, timeout=180)
    run([FF, "-y", "-i", aiff, "-ar", "44100", "-ac", "1", "-c:a", "pcm_s16le", wav], 120)
    return i

# ---------- 2. 截图 ----------
def shot(i):
    png = f"{BASE}/f/{i:03d}.png"
    if os.path.exists(png) and os.path.getsize(png) > 10000:
        return i
    cmd = [CH, "--headless=new", "--disable-gpu", "--no-sandbox", "--hide-scrollbars",
           "--disable-background-networking", "--disable-component-update", "--no-first-run",
           "--disable-extensions", "--disable-default-apps", "--mute-audio",
           "--virtual-time-budget=1200",
           "--window-size=1600,900", f"--screenshot={png}",
           f"file://{BASE}/slide.html?i={i}"]
    try:
        run(cmd, 180)
    except subprocess.TimeoutExpired:
        pass
    return i

def main():
    for d in ("a", "w", "t", "f", "chrome"):
        os.makedirs(f"{BASE}/{d}", exist_ok=True)
    for i, f in enumerate(F):
        open(f"{BASE}/t/{i:03d}.txt", "w", encoding="utf-8").write(f["narration"])

    t0 = time.time()
    print("[1/3] 生成中文讲解语音 ...", flush=True)
    with concurrent.futures.ThreadPoolExecutor(max_workers=4) as ex:
        for k, _ in enumerate(ex.map(tts, range(N)), 1):
            if k % 10 == 0: print("   tts", k, "/", N, flush=True)
    print("   tts done", round(time.time() - t0, 1), "s", flush=True)

    print("[2/3] 逐帧截取演示画面 ...", flush=True)
    t1 = time.time()
    with concurrent.futures.ThreadPoolExecutor(max_workers=6) as ex:
        for k, _ in enumerate(ex.map(shot, range(N)), 1):
            if k % 10 == 0: print("   shot", k, "/", N, flush=True)
    print("   shot done", round(time.time() - t1, 1), "s", flush=True)
    missing = [i for i in range(N) if not os.path.exists(f"{BASE}/f/{i:03d}.png")]
    print("   missing frames:", missing, flush=True)
    if missing:
        for i in missing: shot(i)
        missing = [i for i in range(N) if not os.path.exists(f"{BASE}/f/{i:03d}.png")]
    if missing:
        raise RuntimeError("frames missing: %s" % missing)

    # 时长：语音 + 静音
    durs = []
    for i in range(N):
        w = wave.open(f"{BASE}/w/{i:03d}.wav")
        d = w.getnframes() / w.getframerate()
        w.close()
        durs.append(d + SIL)
    print("   total duration", round(sum(durs), 1), "s", flush=True)

    # 静音片段
    sil = f"{BASE}/w/sil.wav"
    run([FF, "-y", "-f", "lavfi", "-i", "anullsrc=r=44100:cl=mono", "-t", str(SIL),
         "-c:a", "pcm_s16le", sil], 60)

    # 拼接音频（wav concat demuxer）
    alist = f"{BASE}/audio_list.txt"
    with open(alist, "w") as fp:
        for i in range(N):
            fp.write(f"file '{BASE}/w/{i:03d}.wav'\nfile '{sil}'\n")
    run([FF, "-y", "-f", "concat", "-safe", "0", "-i", alist, "-c:a", "pcm_s16le",
         f"{BASE}/voice.wav"], 300)
    run([FF, "-y", "-i", f"{BASE}/voice.wav", "-c:a", "aac", "-b:a", "128k",
         f"{BASE}/voice.m4a"], 300)

    # 图片 concat
    vlist = f"{BASE}/video_list.txt"
    with open(vlist, "w") as fp:
        for i, d in enumerate(durs):
            fp.write(f"file '{BASE}/f/{i:03d}.png'\nduration {d:.3f}\n")
        fp.write(f"file '{BASE}/f/{N-1:03d}.png'\n")

    print("[3/3] 合成 MP4 ...", flush=True)
    t2 = time.time()
    run([FF, "-y", "-f", "concat", "-safe", "0", "-i", vlist,
         "-vf", "fps=30,format=yuv420p", "-c:v", "libx264", "-preset", "veryfast",
         "-crf", "21", "-r", "30", "-s", "1600x900", f"{BASE}/video.mp4"], 900)
    run([FF, "-y", "-i", f"{BASE}/video.mp4", "-i", f"{BASE}/voice.m4a",
         "-c:v", "copy", "-c:a", "aac", "-b:a", "128k", "-shortest", OUT], 300)
    print("   encode done", round(time.time() - t2, 1), "s", flush=True)
    print("OUTPUT", OUT, os.path.getsize(OUT), "bytes", flush=True)

if __name__ == "__main__":
    main()
