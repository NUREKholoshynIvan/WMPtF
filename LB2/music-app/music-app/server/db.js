const fs = require('fs');
const path = require('path');

const FILES = {
  users:     path.join(__dirname, 'data/users.json'),
  tracks:    path.join(__dirname, 'data/tracks.json'),
  playlists: path.join(__dirname, 'data/playlists.json'),
  reviews:   path.join(__dirname, 'data/reviews.json'),
};

function read(key) {
  try { return JSON.parse(fs.readFileSync(FILES[key], 'utf8')); }
  catch { return []; }
}

function write(key, data) {
  fs.writeFileSync(FILES[key], JSON.stringify(data, null, 2));
}

module.exports = { read, write };
