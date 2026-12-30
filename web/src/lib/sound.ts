/** Ambient noise and the finishing chime, synthesised here so there are no audio files or licences. */
export const SOUNDS = ['off', 'rain', 'brown', 'white'] as const;
export type Sound = (typeof SOUNDS)[number];

let context: AudioContext | null = null;
let playing: AudioBufferSourceNode | null = null;

function audio(): AudioContext | null {
  if (typeof AudioContext === 'undefined') return null;
  context ??= new AudioContext();
  void context.resume();
  return context;
}

export function noise(sound: Exclude<Sound, 'off'>, length: number, random = Math.random): Float32Array<ArrayBuffer> {
  const samples = new Float32Array(length);
  let last = 0;
  let drop = 0;
  for (let i = 0; i < length; i++) {
    const white = random() * 2 - 1;
    if (sound === 'white') {
      samples[i] = white * 0.25;
    } else if (sound === 'brown') {
      last = (last + 0.02 * white) / 1.02;
      samples[i] = last * 3.5;
    } else {
      // A soft hiss with short random taps for the drops.
      last = 0.6 * last + 0.4 * white;
      if (random() < 0.0006) drop = 0.7;
      drop *= 0.992;
      samples[i] = last * 0.22 + drop * white * 0.5;
    }
  }
  return samples;
}

export function stopSound() {
  playing?.stop();
  playing = null;
}

export function playSound(sound: Sound, volume: number) {
  stopSound();
  if (sound === 'off') return;
  const ctx = audio();
  if (!ctx) return;
  const buffer = ctx.createBuffer(1, ctx.sampleRate * 8, ctx.sampleRate);
  buffer.copyToChannel(noise(sound, buffer.length), 0);
  const gain = ctx.createGain();
  gain.gain.value = volume;
  playing = ctx.createBufferSource();
  playing.buffer = buffer;
  playing.loop = true;
  playing.connect(gain).connect(ctx.destination);
  playing.start();
}

export function chime() {
  const ctx = audio();
  if (!ctx) return;
  [660, 880].forEach((frequency, index) => {
    const at = ctx.currentTime + index * 0.25;
    const oscillator = ctx.createOscillator();
    const gain = ctx.createGain();
    oscillator.frequency.value = frequency;
    gain.gain.setValueAtTime(0.2, at);
    gain.gain.exponentialRampToValueAtTime(0.001, at + 0.8);
    oscillator.connect(gain).connect(ctx.destination);
    oscillator.start(at);
    oscillator.stop(at + 0.8);
  });
}
