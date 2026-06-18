import { createContext, useContext, useState, useRef } from 'react';

const PlayerCtx = createContext(null);

export function PlayerProvider({ children }) {
  const [current, setCurrent] = useState(null);
  const [playing, setPlaying] = useState(false);
  const [queue, setQueue]     = useState([]);
  const audioRef = useRef(new Audio());

  function play(track) {
    const audio = audioRef.current;
    if (current?.id === track.id) {
      playing ? audio.pause() : audio.play();
      setPlaying(!playing);
      return;
    }
    audio.src = `/api/tracks/${track.id}/stream`;
    audio.play();
    setCurrent(track);
    setPlaying(true);
    audio.onended = () => {
      const idx = queue.findIndex(t => t.id === track.id);
      if (idx !== -1 && idx < queue.length - 1) play(queue[idx + 1]);
      else setPlaying(false);
    };
  }

  function pause() {
    audioRef.current.pause();
    setPlaying(false);
  }

  return (
    <PlayerCtx.Provider value={{ current, playing, queue, setQueue, play, pause, audioRef }}>
      {children}
    </PlayerCtx.Provider>
  );
}

export const usePlayer = () => useContext(PlayerCtx);
