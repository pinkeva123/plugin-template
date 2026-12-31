// ==========================================
// FILE UTAMA PLUGIN FILM (main.js)
// ==========================================

// 1. DATA FILM (Sumber utama daftar tontonan)
const daftarFilm = [
  {
    id: 1,
    judul: "Big Buck Bunny",
    tahun: "2008",
    kategori: "Animasi",
    videoUrl: "https://googleapis.com"
  },
  {
    id: 2,
    judul: "Sintel",
    tahun: "2010",
    kategori: "Fantasi",
    videoUrl: "https://googleapis.com"
  },
  {
    id: 3,
    judul: "Tears of Steel",
    tahun: "2012",
    kategori: "Sci-Fi",
    videoUrl: "https://googleapis.com"
  }
];

// 2. FUNGSI UTAMA (Dijalankan otomatis saat plugin dibuka)
function main() {
  const container = document.getElementById("daftarFilm");
  const inputCari = document.getElementById("kotakCari");

  // Render daftar film pertama kali
  renderList(daftarFilm, container);

  // Aktifkan fitur pencarian jika elemen input tersedia
  if (inputCari) {
    inputCari.addEventListener("input", (e) => {
      const keyword = e.target.value.toLowerCase();
      const hasil = daftarFilm.filter((item) =>
        item.judul.toLowerCase().includes(keyword)
      );
      renderList(hasil, container);
    });
  }
}

// 3. FUNGSI MENAMPILKAN KARTU FILM KE LAYAR
function renderList(data, container) {
  if (!container) return;
  container.innerHTML = "";

  data.forEach((film) => {
    const item = document.createElement("div");
    item.className = "kartu-film";
    item.innerHTML = `
      <div>
        <div class="judul">${film.judul}</div>
        <div class="info">${film.tahun} • ${film.kategori}</div>
      </div>
      <button data-url="${film.videoUrl}">Tonton</button>
    `;

    // Event saat tombol "Tonton" diklik
    item.querySelector("button").addEventListener("click", () => {
      putarVideo(film.videoUrl);
    });

    container.appendChild(item);
  });
}

// 4. FUNGSI MEMUTAR VIDEO
function putarVideo(url) {
  window.open(url, "_blank");
}

// Jalankan fungsi main saat halaman selesai dimuat
document.addEventListener("DOMContentLoaded", main);
