<?php
require_once('../conf/conf.php');

header("Expires: Mon, 26 Jul 1997 05:00:00 GMT");
header("Last-Modified: " . gmdate("D, d M Y H:i:s") . " GMT");
header("Cache-Control: no-store, no-cache, must-revalidate");
header("Cache-Control: post-check=0, pre-check=0", false);
header("Pragma: no-cache");

date_default_timezone_set("Asia/Jakarta");

function tampilkan_tabel_kamar() {
    $list_kelas = ['Kelas 1', 'Kelas 2', 'Kelas 3', 'Kelas Utama', 'Kelas VIP'];
    $html = '';
    
    foreach ($list_kelas as $kelas) {
        $html .= "<div class='kelas'>
                <div class='kelas-header'><i class='fas fa-bed'></i> $kelas</div>
                <div class='tabel-scroll'>
                <table>
                    <thead>
                        <tr>
                            <th>Nama Kamar</th>
                            <th>Bed</th>
                            <th>Terisi</th>
                            <th>Kosong</th>
                        </tr>
                    </thead>
                    <tbody>";

        $_sql = "SELECT bangsal.kd_bangsal, bangsal.nm_bangsal 
                 FROM bangsal 
                 INNER JOIN kamar ON bangsal.kd_bangsal = kamar.kd_bangsal 
                 WHERE bangsal.status='1' AND kamar.statusdata='1' AND kamar.kelas='$kelas'
                 GROUP BY bangsal.kd_bangsal
                 ORDER BY bangsal.nm_bangsal";

        $hasil = bukaquery($_sql);
        $ada_data = false;

        while ($data = mysqli_fetch_array($hasil)) {
            $ada_data = true;
            $kd_bangsal = $data['kd_bangsal'];
            $nm_bangsal = $data['nm_bangsal'];

            $jml = mysqli_fetch_array(bukaquery("SELECT COUNT(*) FROM kamar WHERE statusdata='1' AND kd_bangsal='$kd_bangsal'"))[0];
            $isi = mysqli_fetch_array(bukaquery("SELECT COUNT(*) FROM kamar WHERE statusdata='1' AND kd_bangsal='$kd_bangsal' AND status='ISI'"))[0];
            $kosong = mysqli_fetch_array(bukaquery("SELECT COUNT(*) FROM kamar WHERE statusdata='1' AND kd_bangsal='$kd_bangsal' AND status='KOSONG'"))[0];

            $html .= "<tr>
                    <td>$nm_bangsal</td>
                    <td class='jumlah'>$jml</td>
                    <td class='isi'>$isi</td>
                    <td class='kosong'>$kosong</td>
                  </tr>";
        }

        if (!$ada_data) {
            $html .= "<tr><td colspan='4' style='text-align:center;color:rgba(255,255,255,0.4);padding:20px;font-size:18px;'>Tidak ada kamar untuk $kelas</td></tr>";
        }

        $html .= "   </tbody>
              </table>
              </div>
            </div>";
    }
    return $html;
}

// Jika ada request AJAX
if (isset($_GET['ajax']) && $_GET['ajax'] == 'kamar') {
    echo tampilkan_tabel_kamar();
    exit;
}
?>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Ketersediaan Kamar</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;600;700;800;900&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        * { margin:0; padding:0; box-sizing:border-box; }
        body { 
            font-family: 'Poppins', 'Segoe UI', Tahoma, sans-serif;
            background: transparent;
            color: white;
            padding: 8px;
            overflow: hidden;
            height: 100vh;
        }
        
        /* ===== SCROLL CONTAINER ===== */
        .scroll-container {
            height: 100%;
            overflow: hidden;
            position: relative;
        }
        
        .scroll-track {
            position: relative;
            animation: scrollUp 50s linear infinite;
        }
        
        @keyframes scrollUp {
            0% { transform: translateY(0); }
            100% { transform: translateY(-50%); }
        }
        
        /* Hover untuk pause */
        .scroll-container:hover .scroll-track {
            animation-play-state: paused;
        }
        
        /* ===== STYLE KAMAR - FONT BESAR ===== */
        .kelas {
            background: rgba(255,255,255,0.06);
            border-radius: 12px;
            margin-bottom: 20px;
            overflow: hidden;
            border: 1px solid rgba(255,255,255,0.08);
            box-shadow: 0 4px 20px rgba(0,0,0,0.3);
        }
        
        .kelas-header {
            font-weight: 800;
            background: rgba(76, 201, 240, 0.15);
            color: #4cc9f0;
            padding: 16px 20px;
            font-size: 24px;
            border-bottom: 2px solid rgba(255,255,255,0.08);
            letter-spacing: 0.5px;
            text-shadow: 0 0 30px rgba(76, 201, 240, 0.2);
        }
        
        .kelas-header i {
            margin-right: 12px;
            font-size: 24px;
        }
        
        .tabel-scroll {
            overflow-x: auto;
        }
        
        .tabel-scroll table {
            width: 100%;
            border-collapse: collapse;
            font-size: 20px;
        }
        
        .tabel-scroll th {
            background: rgba(255,255,255,0.06);
            color: rgba(255,255,255,0.8);
            padding: 14px 16px;
            text-align: center;
            font-weight: 700;
            border-bottom: 2px solid rgba(255,255,255,0.08);
            font-size: 18px;
            letter-spacing: 0.3px;
        }
        
        .tabel-scroll td {
            padding: 14px 16px;
            text-align: center;
            border-bottom: 1px solid rgba(255,255,255,0.05);
            color: rgba(255,255,255,0.9);
            font-size: 20px;
            font-weight: 500;
        }
        
        .tabel-scroll td:first-child {
            text-align: left;
            font-weight: 700;
            color: white;
            font-size: 22px;
            padding-left: 20px;
        }
        
        .tabel-scroll .jumlah { 
            color: #e74c3c; 
            font-weight: 700; 
            font-size: 22px;
        }
        .tabel-scroll .isi { 
            color: #f39c12; 
            font-weight: 700; 
            font-size: 22px;
        }
        .tabel-scroll .kosong { 
            color: #2ecc71; 
            font-weight: 700; 
            font-size: 22px;
            text-shadow: 0 0 20px rgba(46, 204, 113, 0.3);
        }
        
        /* Hover effect pada baris */
        .tabel-scroll tbody tr:hover {
            background: rgba(255,255,255,0.05);
        }
        
        /* Scrollbar styling */
        .tabel-scroll::-webkit-scrollbar {
            height: 6px;
        }
        .tabel-scroll::-webkit-scrollbar-track {
            background: rgba(255,255,255,0.05);
            border-radius: 10px;
        }
        .tabel-scroll::-webkit-scrollbar-thumb {
            background: #4cc9f0;
            border-radius: 10px;
        }
    </style>
</head>
<body>
    <div class="scroll-container" id="scrollContainer">
        <div class="scroll-track" id="scrollTrack">
            <?php echo tampilkan_tabel_kamar(); ?>
            <?php echo tampilkan_tabel_kamar(); // Clone untuk infinite scroll ?>
        </div>
    </div>
    
    <script>
        // Fungsi update data
        function updateData() {
            fetch('display-kamar.php?ajax=kamar')
                .then(response => response.text())
                .then(data => {
                    const track = document.getElementById('scrollTrack');
                    // Update konten asli dan clone
                    track.innerHTML = data + data;
                })
                .catch(error => console.error('Error:', error));
        }
        
        // Auto refresh setiap 30 detik
        setInterval(updateData, 30000);
    </script>
</body>
</html>
