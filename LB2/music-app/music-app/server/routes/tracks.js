const router = require('express').Router();
const multer = require('multer');
const path = require('path');
const { v4: uuid } = require('uuid');
const { read, write } = require('../db');
const { auth } = require('../middleware');

const storage = multer.diskStorage({
  destination: 'uploads/tracks/',
  filename: (req, file, cb) => cb(null, uuid() + path.extname(file.originalname)),
});
const upload = multer({ storage, fileFilter: (req, file, cb) => {
  cb(null, file.mimetype.startsWith('audio/'));
}});

const GENRES = ['Pop', 'Rock', 'Hip-Hop', 'Electronic', 'Jazz', 'Classical', 'R&B', 'Indie', 'Metal', 'Folk'];

// Get all tracks
router.get('/', (req, res) => {
  const { genre, search } = req.query;
  let tracks = read('tracks');
  if (genre) tracks = tracks.filter(t => t.genre === genre);
  if (search) tracks = tracks.filter(t =>
    t.title.toLowerCase().includes(search.toLowerCase()) ||
    t.artist.toLowerCase().includes(search.toLowerCase())
  );
  res.json(tracks);
});

router.get('/genres', (req, res) => res.json(GENRES));

// Upload track
router.post('/', auth, upload.single('file'), (req, res) => {
  if (!req.file) return res.status(400).json({ error: 'Файл не завантажено' });
  const { title, artist, genre, album } = req.body;
  if (!title || !artist) return res.status(400).json({ error: 'Назва та виконавець обовʼязкові' });

  const track = {
    id: uuid(), title, artist,
    genre: genre || 'Other',
    album: album || '',
    filename: req.file.filename,
    uploadedBy: req.user.id,
    uploadedByName: req.user.username,
    plays: 0,
    createdAt: new Date().toISOString(),
  };
  const tracks = read('tracks');
  tracks.push(track);
  write('tracks', tracks);
  res.json(track);
});

// Stream track
router.get('/:id/stream', (req, res) => {
  const tracks = read('tracks');
  const track = tracks.find(t => t.id === req.params.id);
  if (!track) return res.status(404).json({ error: 'Не знайдено' });

  // increment plays
  track.plays = (track.plays || 0) + 1;
  write('tracks', tracks);

  res.sendFile(path.resolve('uploads/tracks/' + track.filename));
});

// Download track
router.get('/:id/download', (req, res) => {
  const tracks = read('tracks');
  const track = tracks.find(t => t.id === req.params.id);
  if (!track) return res.status(404).json({ error: 'Не знайдено' });
  res.download(path.resolve('uploads/tracks/' + track.filename), track.title + '.mp3');
});

// Delete track
router.delete('/:id', auth, (req, res) => {
  let tracks = read('tracks');
  const track = tracks.find(t => t.id === req.params.id);
  if (!track) return res.status(404).json({ error: 'Не знайдено' });
  if (track.uploadedBy !== req.user.id)
    return res.status(403).json({ error: 'Немає доступу' });
  tracks = tracks.filter(t => t.id !== req.params.id);
  write('tracks', tracks);
  res.json({ ok: true });
});

module.exports = router;
