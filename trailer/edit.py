"""Cuts the recorded shots to the music and assembles the trailer.

  python edit.py <clips dir> <edit dir (text-*.png, endcard.mp4, mix.wav)> <out.mp4> [--draft]

Each shot is trimmed from its first handle to its cut points on the beat grid; the opening fades in from black; the
title lines fade in over the gameplay; the end card follows the cut to black; the mix is limited and set to -14 LUFS.
"""
import json, os, subprocess, sys

sys.path.insert(0, os.path.dirname(__file__))
import plan

clips, edit, out = sys.argv[1], sys.argv[2], sys.argv[3]
draft = "--draft" in sys.argv
F = plan.FPS
pre = round(plan.PRE * F)

args = ["ffmpeg", "-y", "-loglevel", "error", "-stats"]
filters = []
labels = []
for i, s in enumerate(plan.SHOTS):
    a, b = round(s["start"] * F), round(s["end"] * F)
    args += ["-i", os.path.join(clips, s["name"] + ".mp4")]
    filters.append("[%d:v]trim=start_frame=%d:end_frame=%d,setpts=PTS-STARTPTS,format=yuv444p[v%d]" % (i, pre, pre + b - a, i))
    labels.append("[v%d]" % i)
n = len(plan.SHOTS)
filters.append("%sconcat=n=%d:v=1:a=0,fade=t=in:st=0.45:d=1.6,eq=contrast=1.05:brightness=0.015:saturation=1.1,vignette=angle=PI/9[g]" % ("".join(labels), n))

# title lines
prev = "g"
k = n
for i, (text, t0, t1, style) in enumerate(plan.TEXT):
    dur = t1 - t0
    args += ["-loop", "1", "-framerate", str(F), "-t", "%.3f" % dur, "-i", os.path.join(edit, "text-%d.png" % i)]
    filters.append("[%d:v]format=rgba,fade=t=in:st=0:d=0.25:alpha=1,fade=t=out:st=%.3f:d=0.3:alpha=1,setpts=PTS-STARTPTS+%.3f/TB[t%d]"
                   % (k, max(dur - 0.3, 0.3), t0, i))
    filters.append("[%s][t%d]overlay=x=0:y='12*max(0\\,1-(t-%.3f)/0.35)':eof_action=pass:enable='between(t\\,%.3f\\,%.3f)'[o%d]"
                   % (prev, i, t0, t0, t1, i))
    prev = "o%d" % i
    k += 1

# end card after the cut to black
args += ["-i", os.path.join(edit, "endcard.mp4")]
filters.append("[%d:v]format=yuv444p,setpts=PTS-STARTPTS[end]" % k)
filters.append("[%s][end]concat=n=2:v=1:a=0,format=yuv420p[vout]" % prev)
k += 1

#the mix, limited and measured, then set to -14 LUFS in a second pass (one pass lands off target)
limited = os.path.join(edit, "mix-limited.wav")
subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", os.path.join(edit, "mix.wav"),
                "-af", "alimiter=limit=0.84:attack=3:release=60:level=false", "-c:a", "pcm_f32le", limited], check=True)
probe = subprocess.run(["ffmpeg", "-hide_banner", "-nostats", "-i", limited, "-af", "loudnorm=I=-14:TP=-1.5:LRA=11:print_format=json",
                        "-f", "null", "-"], capture_output=True, text=True).stderr
m = json.loads(probe[probe.rindex("{"):probe.rindex("}") + 1])
args += ["-i", limited]
filters.append(("[%d:a]loudnorm=I=-14:TP=-1.5:LRA=11:measured_I=%s:measured_TP=%s:measured_LRA=%s:measured_thresh=%s:offset=%s:linear=true,"
                "aresample=48000[aout]") % (k, m["input_i"], m["input_tp"], m["input_lra"], m["input_thresh"], m["target_offset"]))

args += ["-filter_complex", ";".join(filters), "-map", "[vout]", "-map", "[aout]", "-r", str(F),
         "-c:v", "libx264", "-preset", "veryfast" if draft else "slow", "-crf", "20" if draft else "16", "-profile:v", "high",
         "-c:a", "aac", "-b:a", "320k", "-movflags", "+faststart", "-shortest", out]
subprocess.run(args, check=True)
print("wrote", out)
