"""Writes the recording job for the capture mod into the game's data folder.

  python job.py <map .msav> <clips out dir> <game data dir> [crf]

The capture mod reads (and deletes) eclipse-trailer-job.json on the next start of the game.
"""
import json, os, shutil, sys

sys.path.insert(0, os.path.dirname(__file__))
import plan

map_file, clips, data = sys.argv[1], sys.argv[2], sys.argv[3]
crf = int(sys.argv[4]) if len(sys.argv) > 4 else 10
os.makedirs(clips, exist_ok=True)
job = {"map": os.path.abspath(map_file).replace("\\", "/"), "out": os.path.abspath(clips).replace("\\", "/"),
       "ffmpeg": shutil.which("ffmpeg").replace("\\", "/"), "fps": plan.FPS, "fullscreen": True, "lasers": 55,
       "warmup": 720, "crf": crf, "preset": "fast", "shots": plan.job_shots(), "quit": True}
with open(os.path.join(data, "eclipse-trailer-job.json"), "w") as f:
    json.dump(job, f, indent=1)
print(len(job["shots"]), "shots,", sum(s["frames"] for s in job["shots"]), "frames")
