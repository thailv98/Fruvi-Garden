#!/usr/bin/env python3
"""Generates every Fruvi Garden sound effect and music loop procedurally.

All audio is synthesized from scratch by this script (sine/noise synthesis), so the
assets are 100% original and owned by the project. Output: app/src/main/res/raw/*.wav
(16-bit mono PCM). Run: python3 tools/generate_audio.py
"""
import math, os, random, struct, wave

RATE = 22050
OUT = os.path.join(os.path.dirname(__file__), '..', 'app', 'src', 'main', 'res', 'raw')
random.seed(7)

def write(name, samples, rate=RATE):
    os.makedirs(OUT, exist_ok=True)
    peak = max(1e-6, max(abs(s) for s in samples))
    gain = 0.85 / peak if peak > 0.85 else 1.0
    with wave.open(os.path.join(OUT, name + '.wav'), 'wb') as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(rate)
        w.writeframes(b''.join(struct.pack('<h', int(max(-1, min(1, s * gain)) * 32000)) for s in samples))

def env(i, n, attack=0.01, release=0.3):
    t = i / RATE; dur = n / RATE
    a = min(1.0, t / attack) if attack > 0 else 1.0
    r = min(1.0, (dur - t) / release) if release > 0 else 1.0
    return max(0.0, a * r)

def tone(freq, dur, vol=0.5, decay=6.0, harmonics=(1, 0.5, 0.25)):
    n = int(dur * RATE); out = []
    for i in range(n):
        t = i / RATE
        s = sum(h * math.sin(2 * math.pi * freq * (k + 1) * t) for k, h in enumerate(harmonics))
        out.append(vol * s * math.exp(-decay * t) * min(1, t / 0.004))
    return out

def marimba(freq, dur, vol=0.5):
    n = int(dur * RATE); out = []
    for i in range(n):
        t = i / RATE
        s = math.sin(2 * math.pi * freq * t) + 0.35 * math.sin(2 * math.pi * freq * 4.0 * t) * math.exp(-18 * t)
        out.append(vol * s * math.exp(-4.5 * t) * min(1, t / 0.003))
    return out

def mix(dst, src, offset, gain=1.0):
    start = int(offset * RATE)
    need = start + len(src)
    if need > len(dst): dst.extend([0.0] * (need - len(dst)))
    for i, s in enumerate(src): dst[start + i] += s * gain
    return dst

def noise_sweep(dur, f0, f1, vol=0.6):
    n = int(dur * RATE); out = []; lp = 0.0
    for i in range(n):
        t = i / n
        cutoff = f0 + (f1 - f0) * t
        alpha = min(1.0, 2 * math.pi * cutoff / RATE)
        lp += alpha * (random.uniform(-1, 1) - lp)
        out.append(vol * lp * math.sin(math.pi * t))
    return out

def note(n):  # MIDI to Hz
    return 440.0 * 2 ** ((n - 69) / 12)

def sfx():
    write('sfx_slice', [s * 1.8 for s in noise_sweep(0.16, 6000, 900, 0.9)])
    sp = noise_sweep(0.22, 1800, 400, 0.5)
    for k in range(4):
        mix(sp, tone(500 + k * 170 + random.uniform(-40, 40), 0.09, 0.25, 30), 0.02 + k * 0.035)
    write('sfx_splash', sp)
    n = int(0.08 * RATE)
    write('sfx_button', [0.6 * math.sin(2 * math.pi * (620 + 500 * i / n) * i / RATE) * env(i, n, 0.003, 0.05) for i in range(n)])
    ach = []
    for k, m in enumerate([72, 76, 79, 84]):
        mix(ach, marimba(note(m), 0.5, 0.45), k * 0.09)
    mix(ach, tone(note(88), 0.6, 0.15, 4), 0.36)
    write('sfx_achievement', ach)
    ch = []
    mix(ch, tone(note(84), 0.6, 0.35, 5, (1, 0.3, 0.1)), 0)
    mix(ch, tone(note(91), 0.6, 0.3, 5, (1, 0.3, 0.1)), 0.08)
    write('sfx_garden', ch)
    n = int(1.6 * RATE); bl = []; lp = 0.0
    for i in range(n):
        t = i / RATE
        f = 95 + 25 * math.sin(2 * math.pi * 3 * t)
        saw = 2 * ((f * t) % 1.0) - 1
        lp += 0.2 * (random.uniform(-1, 1) - lp)
        bl.append((0.35 * saw + 0.25 * lp) * env(i, n, 0.15, 0.3))
    write('sfx_blender', bl)
    c = []; mix(c, marimba(note(76), 0.3, 0.5), 0); mix(c, marimba(note(83), 0.4, 0.5), 0.1)
    write('sfx_correct', c)
    wr = []; mix(wr, tone(note(57), 0.25, 0.4, 8, (1, 0.2)), 0); mix(wr, tone(note(53), 0.3, 0.4, 8, (1, 0.2)), 0.12)
    write('sfx_wrong', wr)
    n = int(0.22 * RATE)
    write('sfx_miss', [0.7 * math.sin(2 * math.pi * (160 - 90 * i / n) * i / RATE) * math.exp(-12 * i / RATE) for i in range(n)])
    co = []; mix(co, tone(note(83), 0.12, 0.4, 10, (1, 0.4)), 0); mix(co, tone(note(88), 0.3, 0.4, 7, (1, 0.4)), 0.07)
    write('sfx_coin', co)
    n = int(0.35 * RATE)
    write('sfx_combo', [0.5 * math.sin(2 * math.pi * (400 + 900 * (i / n) ** 2) * i / RATE) * env(i, n, 0.01, 0.1) for i in range(n)])
    wa = []
    for k in range(6):
        mix(wa, tone(900 + random.uniform(-200, 400), 0.06, 0.3, 40, (1,)), k * 0.06 + random.uniform(0, 0.02))
    mix(wa, noise_sweep(0.4, 3000, 1500, 0.15), 0)
    write('sfx_water', wa)
    hv = []; mix(hv, tone(300, 0.1, 0.5, 25), 0)
    for k, m in enumerate([79, 84, 88]): mix(hv, marimba(note(m), 0.3, 0.3), 0.05 + k * 0.06)
    write('sfx_harvest', hv)
    # Fruit Music xylophone: C major scale C5..C6
    for idx, m in enumerate([72, 74, 76, 77, 79, 81, 83, 84]):
        write('note_%d' % idx, marimba(note(m), 0.9, 0.6))

def music(name, bpm, progression, melody, bass_pattern, lead_gain=0.32):
    beat = 60.0 / bpm
    bars = len(progression)
    total = bars * 4 * beat
    out = [0.0] * int(total * RATE + RATE)
    for b, chord in enumerate(progression):
        t0 = b * 4 * beat
        for k, off in enumerate(bass_pattern):
            mix(out, tone(note(chord[0] - 12), beat * 0.9, 0.28, 3.5, (1, 0.3)), t0 + off * beat)
        for k in range(4):
            for m in chord:
                mix(out, tone(note(m), beat * 0.8, 0.07, 5, (1, 0.2)), t0 + k * beat + 0.5 * beat)
    t = 0.0
    for m, d in melody:
        if m is not None:
            mix(out, marimba(note(m), min(1.2, d * beat + 0.3), lead_gain), t)
        t += d * beat
    n = int(total * RATE)
    out = out[:n]
    # gentle crossfade so the loop is seamless
    fade = int(0.03 * RATE)
    for i in range(fade):
        out[i] *= i / fade
        out[n - 1 - i] *= i / fade
    write(name, out, RATE)

def main():
    sfx()
    C, G, Am, F, Dm, Em = [60, 64, 67], [55, 59, 62], [57, 60, 64], [53, 57, 60], [62, 65, 69], [64, 67, 71]
    garden_mel = [(72, 1), (74, 1), (76, 2), (79, 1), (76, 1), (74, 2), (72, 1), (69, 1), (71, 2), (74, 2), (72, 1), (74, 1), (76, 1), (77, 1),
                  (79, 2), (76, 2), (77, 1), (76, 1), (74, 1), (72, 1), (74, 4), (76, 1), (79, 1), (81, 2), (79, 1), (77, 1), (76, 2), (74, 1), (72, 1), (71, 1), (72, 1), (72, 4)]
    music('music_garden', 92, [C, G, Am, F, C, Dm, G, C], garden_mel, [0, 2])
    play_mel = [(76, 0.5), (79, 0.5), (84, 1), (83, 0.5), (81, 0.5), (79, 1), (77, 0.5), (79, 0.5), (81, 1), (79, 1), (76, 0.5), (74, 0.5), (72, 1), (74, 1), (76, 1), (None, 1),
                (81, 0.5), (79, 0.5), (77, 1), (76, 0.5), (74, 0.5), (72, 1), (74, 0.5), (76, 0.5), (77, 1), (79, 1), (84, 0.5), (83, 0.5), (81, 0.5), (79, 0.5), (77, 1), (76, 1), (72, 2), (None, 2)]
    music('music_playful', 118, [C, Am, F, G, C, Em, F, G], play_mel, [0, 1, 2, 3], 0.28)

def to_ogg(name):
    """Music loops are compressed to Ogg Vorbis with ffmpeg (if installed) to keep the APK small."""
    import shutil, subprocess
    if not shutil.which('ffmpeg'):
        return
    src = os.path.join(OUT, name + '.wav')
    subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', src, '-c:a', 'libvorbis', '-q:a', '3',
                    os.path.join(OUT, name + '.ogg')], check=True)
    os.remove(src)

if __name__ == '__main__':
    main()
    to_ogg('music_garden')
    to_ogg('music_playful')
