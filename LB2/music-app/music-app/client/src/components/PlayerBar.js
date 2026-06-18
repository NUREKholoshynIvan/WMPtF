import { useState, useEffect } from 'react';
import { usePlayer } from '../context/PlayerContext';
import './PlayerBar.css';

export default function PlayerBar() {
  const { current, playing, play, pause, audioRef } = usePlayer();
  const [progress, setProgress] = useState(0);
  const [duration, setDuration] = useState(0);

  useEffect(() => {
    const audio = audioRef.current;
    const onTime = () => setProgress(audio.currentTime);
    const onLoad = () => setDuration(audio.duration);
    audio.addEventListener('timeupdate', onTime);
    audio.addEventListener('loadedmetadata', onLoad);
    return () => { audio.removeEventListener('timeupdate', onTime); audio.removeEventListener('loadedmetadata', onLoad); };
  }, [audioRef]);

  if (!current) return null;

  function fmt(s) {
    if (!s || isNaN(s)) return '0:00';
    return `${Math.floor(s/60)}:${String(Math.floor(s%60)).padStart(2,'0')}`;
  }

  function seek(e) {
    const val = Number(e.target.value);
    audioRef.current.currentTime = val;
    setProgress(val);
  }

  return (
    <div className="player-bar">
      <div className="player-bar__info">
        <span className="player-bar__title">{current.title}</span>
        <span className="player-bar__artist">{current.artist}</span>
      </div>
      <div className="player-bar__controls">
        <button className="player-bar__btn" onClick={() => playing ? pause() : play(current)}>
          {playing ? '⏸' : '▶️'}
        </button>
        <span className="player-bar__time">{fmt(progress)}</span>
        <input className="player-bar__seek" type="range" min={0} max={duration || 0}
          value={progress} onChange={seek} />
        <span className="player-bar__time">{fmt(duration)}</span>
      </div>
      <div className="player-bar__vol">
        🔊 <input type="range" min={0} max={1} step={0.05}
          defaultValue={1}
          onChange={e => { audioRef.current.volume = e.target.value; }} />
      </div>
    </div>
  );
}
