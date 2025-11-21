# 🎧 BeatWave – Next-Gen Music Streaming Web App

BeatWave is a full-stack music streaming application that allows users to explore songs, create playlists, follow artists, and stream music seamlessly. The platform includes role-based access for both users and administrators, supports file uploads, and dynamically generates artist playlists.

---

## 🚀 Features

### 👤 User Features
- Login authentication (User / Admin role)
- Play songs using an integrated audio player
- Create and rename playlists
- Add songs to playlists
- View featured artists with images
- Search and follow/unfollow artists
- Auto-generated playlist for followed artists
- Dynamic UI with animations & responsive layout

### 🧑‍💼 Admin Features
- Upload songs (with MP3 file support)
- Upload artist images (no URL required)
- Create and manage artists
- Auto-associate songs with artist-based playlists

### 🎧 Music & Playlist Features
- MP3 uploads handled with MultipartFile
- Songs stored in the database with file path URLs
- Artist image uploads served as static resources
- Auto-addition of top songs to artist playlist on follow

---

## 🛠 Tech Stack

| Layer | Technology |
|-------|------------|
| Frontend | HTML, CSS, JavaScript |
| Backend | Spring Boot (Java) |
| Database | MySQL |
| File Storage | Local uploads (Static Resources) |
| Build Tool | Maven |
| Server | Embedded Tomcat |

---

## 🏗 System Architecture

