<?php
require_once('../conf/conf.php');

date_default_timezone_set("Asia/Jakarta");
$tanggal = date("Y-m-d");
$jamNow  = date("H:i:s");

// MAPPING HURUF - HANYA 3 LOKET
$typeMap = [
    'Loket Pendaftaran' => 'A',
    'Loket Kasir' => 'B',
    'Loket Informasi' => 'C'
];

// AJAX HANDLER
if (isset($_GET['ajax']) && $_GET['ajax'] == 'getQueueStatus') {
    header('Content-Type: application/json');
    $queueStatus = [];

    foreach ($typeMap as $type => $prefix) {
        $currentQuery = "SELECT noantrian, start_time FROM antrian_loket 
                        WHERE type='$type' AND postdate='$tanggal' 
                        AND status='Dipanggil' 
                        ORDER BY start_time DESC LIMIT 1";
        $currentResult = mysqli_fetch_array(bukaquery($currentQuery));
        $currentNumber = $currentResult ? $currentResult['noantrian'] : null;
        $startTime = $currentResult ? $currentResult['start_time'] : null;

        $waitingQuery = "SELECT noantrian FROM antrian_loket 
                        WHERE type='$type' AND postdate='$tanggal' 
                        AND status='Menunggu' 
                        ORDER BY CAST(noantrian AS UNSIGNED) ASC";
        $waitingResult = bukaquery($waitingQuery);
        
        $waitingList = [];
        if ($waitingResult) {
            while ($row = mysqli_fetch_array($waitingResult)) {
                $waitingList[] = $row['noantrian'];
            }
        }

        $lastQuery = "SELECT noantrian FROM antrian_loket 
                      WHERE type='$type' AND postdate='$tanggal' 
                      AND status='Selesai' 
                      ORDER BY end_time DESC LIMIT 1";
        $lastResult = mysqli_fetch_array(bukaquery($lastQuery));
        $lastNumber = $lastResult ? $lastResult['noantrian'] : null;

        $queueStatus[$type] = [
            'current' => $currentNumber,
            'start_time' => $startTime,
            'waiting_list' => $waitingList,
            'last_completed' => $lastNumber,
            'prefix' => $prefix,
            'remaining' => count($waitingList)
        ];
    }

    echo json_encode($queueStatus);
    exit;
}

// PLAY - Panggil antrian berikutnya
if (isset($_GET['play']) && isset($_GET['type']) && isset($_GET['no'])) {
    $type = $_GET['type'];
    $no   = $_GET['no'];
    
    $checkQuery = "SELECT status FROM antrian_loket 
                   WHERE type='$type' AND noantrian='$no' AND postdate='$tanggal'";
    $checkResult = mysqli_fetch_array(bukaquery($checkQuery));
    
    if ($checkResult && $checkResult['status'] == 'Menunggu') {
        $updateQuery = "UPDATE antrian_loket 
                       SET status='Dipanggil', start_time='$jamNow' 
                       WHERE type='$type' AND noantrian='$no' AND postdate='$tanggal'";
        bukaquery($updateQuery);
    }

    if (isset($_GET['ajax'])) {
        header('Content-Type: application/json');
        echo json_encode([
            'status' => 'success', 
            'action' => 'play', 
            'type' => $type, 
            'no' => $no,
            'prefix' => $typeMap[$type]
        ]);
        exit;
    }
}

// ULANGI - Panggil ulang antrian yang sedang dipanggil
if (isset($_GET['ulangi']) && isset($_GET['type']) && isset($_GET['no'])) {
    $type = $_GET['type'];
    $no = $_GET['no'];

    $checkQuery = "SELECT status FROM antrian_loket 
                   WHERE type='$type' AND noantrian='$no' AND postdate='$tanggal'";
    $checkResult = mysqli_fetch_array(bukaquery($checkQuery));
    
    if ($checkResult && $checkResult['status'] == 'Dipanggil') {
        $updateQuery = "UPDATE antrian_loket 
                       SET start_time='$jamNow' 
                       WHERE type='$type' AND noantrian='$no' AND postdate='$tanggal'";
        bukaquery($updateQuery);
    }

    if (isset($_GET['ajax'])) {
        header('Content-Type: application/json');
        echo json_encode([
            'status' => 'success',
            'action' => 'ulangi',
            'type' => $type,
            'no' => $no,
            'prefix' => $typeMap[$type]
        ]);
        exit;
    }
}

// BERIKUTNYA - Tandai antrian selesai dan lanjut ke berikutnya
if (isset($_GET['berikutnya']) && isset($_GET['type']) && isset($_GET['no'])) {
    $type = $_GET['type'];
    $no = $_GET['no'];

    // Tandai antrian saat ini sebagai Selesai
    $updateQuery = "UPDATE antrian_loket 
                   SET status='Selesai', end_time='$jamNow' 
                   WHERE type='$type' AND noantrian='$no' AND postdate='$tanggal'";
    bukaquery($updateQuery);

    // Cari antrian berikutnya yang menunggu
    $nextQuery = "SELECT noantrian FROM antrian_loket 
                  WHERE type='$type' AND postdate='$tanggal' AND status='Menunggu' 
                  ORDER BY CAST(noantrian AS UNSIGNED) ASC LIMIT 1";
    $nextResult = mysqli_fetch_array(bukaquery($nextQuery));
    
    $nextNumber = $nextResult ? $nextResult['noantrian'] : null;

    if (isset($_GET['ajax'])) {
        header('Content-Type: application/json');
        echo json_encode([
            'status' => 'success',
            'action' => 'berikutnya',
            'type' => $type,
            'no' => $no,
            'next' => $nextNumber,
            'prefix' => $typeMap[$type]
        ]);
        exit;
    }
}

// LEWATI - Skip antrian yang sedang dipanggil (tandai selesai)
if (isset($_GET['lewait']) && isset($_GET['type']) && isset($_GET['no'])) {
    $type = $_GET['type'];
    $no = $_GET['no'];

    // Tandai antrian saat ini sebagai Selesai (dilewati)
    $updateQuery = "UPDATE antrian_loket 
                   SET status='Selesai', end_time='$jamNow' 
                   WHERE type='$type' AND noantrian='$no' AND postdate='$tanggal'";
    bukaquery($updateQuery);

    // Cari antrian berikutnya yang menunggu
    $nextQuery = "SELECT noantrian FROM antrian_loket 
                  WHERE type='$type' AND postdate='$tanggal' AND status='Menunggu' 
                  ORDER BY CAST(noantrian AS UNSIGNED) ASC LIMIT 1";
    $nextResult = mysqli_fetch_array(bukaquery($nextQuery));
    
    $nextNumber = $nextResult ? $nextResult['noantrian'] : null;

    if (isset($_GET['ajax'])) {
        header('Content-Type: application/json');
        echo json_encode([
            'status' => 'success',
            'action' => 'lewait',
            'type' => $type,
            'no' => $no,
            'next' => $nextNumber,
            'prefix' => $typeMap[$type]
        ]);
        exit;
    }
}

$setting = mysqli_fetch_array(bukaquery("SELECT nama_instansi, alamat_instansi, kabupaten, propinsi, kontak, email, logo FROM setting"));
?>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
    <title>Queue Management</title>
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        html, body {
            width: 100%;
            height: 100%;
            overflow: hidden;
        }

        body {
            font-family: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif;
            background: #0f172a;
            color: #e8eaed;
            display: flex;
            flex-direction: column;
            height: 100vh;
            padding: 14px 18px 14px 18px;
        }

        .app-header {
            background: rgba(255, 255, 255, 0.06);
            backdrop-filter: blur(12px);
            -webkit-backdrop-filter: blur(12px);
            border: 1px solid rgba(255, 255, 255, 0.08);
            border-radius: 12px;
            padding: 12px 22px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            flex-shrink: 0;
            margin-bottom: 14px;
        }

        .app-header .brand {
            display: flex;
            align-items: center;
            gap: 12px;
        }

        .app-header .brand .logo {
            width: 34px;
            height: 34px;
            background: linear-gradient(135deg, #4cc9f0, #7209b7);
            border-radius: 8px;
            display: flex;
            align-items: center;
            justify-content: center;
            color: white;
            font-size: 15px;
        }

        .app-header .brand h1 {
            font-size: 16px;
            font-weight: 600;
            color: #f1f5f9;
            letter-spacing: -0.2px;
        }

        .app-header .brand .sub {
            font-size: 12px;
            color: #94a3b8;
            font-weight: 400;
            margin-left: 2px;
        }

        .app-header .header-right {
            display: flex;
            align-items: center;
            gap: 16px;
        }

        .app-header .header-right .date {
            font-size: 13px;
            color: #94a3b8;
        }

        .app-header .header-right .status {
            display: flex;
            align-items: center;
            gap: 6px;
            font-size: 12px;
            color: #94a3b8;
        }

        .app-header .header-right .status .dot {
            width: 6px;
            height: 6px;
            border-radius: 50%;
            background: #4cc9f0;
        }

        .app-header .header-right .status .dot.offline {
            background: #ef4444;
        }

        .main-layout {
            display: flex;
            gap: 14px;
            flex: 1;
            min-height: 0;
        }

        .queue-grid {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 12px;
            flex: 1;
            align-content: start;
        }

        .queue-card {
            background: rgba(255, 255, 255, 0.05);
            backdrop-filter: blur(10px);
            -webkit-backdrop-filter: blur(10px);
            border: 1px solid rgba(255, 255, 255, 0.08);
            border-radius: 12px;
            padding: 14px 16px 16px;
            display: flex;
            flex-direction: column;
            transition: border-color 0.2s ease;
        }

        .queue-card.active {
            border-color: #4cc9f0;
            background: rgba(76, 201, 240, 0.06);
        }

        .queue-card .card-top {
            display: flex;
            align-items: center;
            gap: 10px;
            padding-bottom: 10px;
            border-bottom: 1px solid rgba(255, 255, 255, 0.06);
            margin-bottom: 10px;
        }

        .queue-card .card-top .icon {
            width: 30px;
            height: 30px;
            border-radius: 6px;
            display: flex;
            align-items: center;
            justify-content: center;
            color: white;
            font-size: 12px;
            flex-shrink: 0;
        }

        .icon-pendaftaran { background: #2a9d8f; }
        .icon-kasir { background: #457b9d; }
        .icon-informasi { background: #e67e22; }

        .queue-card .card-top .name {
            font-size: 13px;
            font-weight: 500;
            color: #f1f5f9;
            flex: 1;
        }

        .queue-card .card-top .prefix {
            font-size: 11px;
            font-weight: 600;
            color: #94a3b8;
            background: rgba(255, 255, 255, 0.06);
            padding: 2px 10px;
            border-radius: 4px;
            letter-spacing: 0.5px;
        }

        .queue-card .numbers {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 8px;
            margin-bottom: 10px;
        }

        .queue-card .numbers .num-box {
            background: rgba(0, 0, 0, 0.3);
            border-radius: 6px;
            padding: 8px 6px;
            text-align: center;
            border: 1px solid rgba(255, 255, 255, 0.06);
        }

        .queue-card .numbers .num-box .label {
            font-size: 9px;
            font-weight: 500;
            text-transform: uppercase;
            letter-spacing: 0.5px;
            color: #94a3b8;
            margin-bottom: 1px;
        }

        .queue-card .numbers .num-box .value {
            font-size: 22px;
            font-weight: 600;
            font-family: 'Inter', monospace;
            letter-spacing: 0.5px;
            color: #f1f5f9;
        }

        .queue-card .numbers .num-box.current {
            border-color: rgba(76, 201, 240, 0.3);
            background: rgba(76, 201, 240, 0.08);
        }

        .queue-card .numbers .num-box.current .value {
            color: #4cc9f0;
        }

        .queue-card .numbers .num-box.empty .value {
            color: #475569;
        }

        .queue-card .remaining {
            font-size: 11px;
            color: #94a3b8;
            text-align: center;
            padding: 4px 0 10px;
            border-top: 1px solid rgba(255, 255, 255, 0.06);
            margin-bottom: 10px;
        }

        .queue-card .remaining strong {
            color: #f1f5f9;
            font-weight: 500;
        }

        .queue-card .actions {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 5px;
            margin-top: auto;
        }

        .queue-card .actions .btn {
            padding: 7px 8px;
            border: none;
            border-radius: 6px;
            font-size: 11px;
            font-weight: 500;
            cursor: pointer;
            transition: background 0.15s ease;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 5px;
            font-family: 'Inter', sans-serif;
            color: white;
            min-height: 30px;
        }

        .queue-card .actions .btn:active:not(:disabled) {
            transform: scale(0.97);
        }

        .queue-card .actions .btn:disabled {
            opacity: 0.3;
            cursor: not-allowed;
        }

        .btn-play {
            background: #2a9d8f;
        }
        .btn-play:hover:not(:disabled) {
            background: #21867a;
        }

        .btn-ulangi {
            background: #e67e22;
        }
        .btn-ulangi:hover:not(:disabled) {
            background: #d35400;
        }

        .btn-berikutnya {
            background: #457b9d;
        }
        .btn-berikutnya:hover:not(:disabled) {
            background: #2d6a8a;
        }

        .btn-lewait {
            background: #6c757d;
        }
        .btn-lewait:hover:not(:disabled) {
            background: #5a6268;
        }

        .btn-waiting {
            background: rgba(255, 255, 255, 0.04);
            color: #475569;
            cursor: not-allowed;
            grid-column: 1 / -1;
        }

        .btn-disabled {
            background: rgba(255, 255, 255, 0.04);
            color: #475569;
            cursor: not-allowed;
        }

        .side-panel {
            background: rgba(255, 255, 255, 0.05);
            backdrop-filter: blur(10px);
            -webkit-backdrop-filter: blur(10px);
            border: 1px solid rgba(255, 255, 255, 0.08);
            border-radius: 12px;
            padding: 16px 18px 18px;
            width: 260px;
            flex-shrink: 0;
            display: flex;
            flex-direction: column;
        }

        .side-panel .panel-title {
            font-size: 13px;
            font-weight: 600;
            color: #f1f5f9;
            margin-bottom: 10px;
            display: flex;
            align-items: center;
            gap: 8px;
        }

        .side-panel .panel-title i {
            color: #4cc9f0;
            font-size: 14px;
        }

        .side-panel textarea {
            width: 100%;
            min-height: 70px;
            padding: 10px 12px;
            border: 1px solid rgba(255, 255, 255, 0.08);
            border-radius: 6px;
            font-size: 12px;
            font-family: 'Inter', sans-serif;
            resize: none;
            transition: border-color 0.15s ease;
            background: rgba(0, 0, 0, 0.3);
            color: #f1f5f9;
            line-height: 1.5;
            flex: 1;
        }

        .side-panel textarea:focus {
            outline: none;
            border-color: rgba(76, 201, 240, 0.4);
        }

        .side-panel textarea::placeholder {
            color: #475569;
        }

        .side-panel .btn-announce {
            width: 100%;
            margin-top: 10px;
            padding: 9px;
            border: none;
            border-radius: 6px;
            font-size: 12px;
            font-weight: 500;
            cursor: pointer;
            transition: background 0.15s ease;
            background: #2a9d8f;
            color: white;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 6px;
            font-family: 'Inter', sans-serif;
        }

        .side-panel .btn-announce:hover {
            background: #21867a;
        }

        .side-panel .btn-announce:active {
            transform: scale(0.98);
        }

        .side-panel .divider {
            border: none;
            border-top: 1px solid rgba(255, 255, 255, 0.06);
            margin: 12px 0 8px;
        }

        .side-panel .footer-text {
            font-size: 10px;
            color: #475569;
            text-align: center;
            margin-top: auto;
            padding-top: 6px;
        }

        .loading-overlay {
            position: fixed;
            inset: 0;
            background: rgba(15, 23, 42, 0.85);
            display: none;
            align-items: center;
            justify-content: center;
            z-index: 9999;
        }

        .loading-overlay.active {
            display: flex;
        }

        .loading-spinner {
            width: 28px;
            height: 28px;
            border: 3px solid rgba(255, 255, 255, 0.08);
            border-top-color: #4cc9f0;
            border-radius: 50%;
            animation: spin 0.7s linear infinite;
        }

        @keyframes spin {
            to { transform: rotate(360deg); }
        }

        .toast {
            position: fixed;
            bottom: 20px;
            right: 20px;
            padding: 10px 18px;
            border-radius: 8px;
            font-size: 12px;
            font-weight: 500;
            z-index: 10000;
            opacity: 0;
            transform: translateY(10px);
            transition: all 0.25s ease;
            max-width: 350px;
            background: rgba(30, 41, 59, 0.95);
            backdrop-filter: blur(10px);
            border: 1px solid rgba(255, 255, 255, 0.08);
            color: #f1f5f9;
            border-left: 3px solid #4cc9f0;
        }

        .toast.show {
            opacity: 1;
            transform: translateY(0);
        }

        .toast.error {
            border-left-color: #ef4444;
        }

        .toast.success {
            border-left-color: #06d6a0;
        }

        @media (max-width: 1200px) {
            .queue-grid {
                grid-template-columns: repeat(2, 1fr);
            }
        }

        @media (max-width: 992px) {
            .main-layout {
                flex-direction: column;
            }

            .side-panel {
                width: 100%;
                flex-direction: row;
                flex-wrap: wrap;
                align-items: center;
                gap: 10px;
                padding: 12px 16px;
            }

            .side-panel .panel-title {
                margin-bottom: 0;
                width: auto;
            }

            .side-panel textarea {
                min-height: 36px;
                flex: 1;
                min-width: 120px;
            }

            .side-panel .btn-announce {
                margin-top: 0;
                width: auto;
                padding: 7px 16px;
            }

            .side-panel .divider {
                display: none;
            }

            .side-panel .footer-text {
                display: none;
            }

            .queue-grid {
                grid-template-columns: repeat(2, 1fr);
            }
        }

        @media (max-width: 640px) {
            body {
                padding: 10px 12px 10px 12px;
            }

            .app-header {
                padding: 10px 14px;
                flex-wrap: wrap;
                gap: 6px;
            }

            .app-header .brand h1 {
                font-size: 14px;
            }

            .app-header .brand .sub {
                display: none;
            }

            .app-header .header-right .date {
                font-size: 11px;
            }

            .queue-grid {
                grid-template-columns: 1fr;
                gap: 10px;
            }

            .queue-card {
                padding: 12px 14px 14px;
            }

            .queue-card .numbers .num-box .value {
                font-size: 20px;
            }

            .side-panel {
                flex-direction: column;
                align-items: stretch;
                padding: 12px 14px;
            }

            .side-panel textarea {
                min-height: 44px;
            }

            .side-panel .btn-announce {
                width: 100%;
            }

            .toast {
                left: 16px;
                right: 16px;
                bottom: 16px;
                max-width: none;
            }
        }

        ::-webkit-scrollbar {
            width: 3px;
            height: 3px;
        }
        ::-webkit-scrollbar-track {
            background: transparent;
        }
        ::-webkit-scrollbar-thumb {
            background: rgba(255, 255, 255, 0.1);
            border-radius: 3px;
        }
        ::-webkit-scrollbar-thumb:hover {
            background: rgba(255, 255, 255, 0.16);
        }
    </style>
</head>
<body>
    <div class="loading-overlay" id="loadingOverlay">
        <div class="loading-spinner"></div>
    </div>

    <div class="toast" id="toast"></div>

    <header class="app-header">
        <div class="brand">
            <div class="logo"><i class="fas fa-layer-group"></i></div>
            <div>
                <h1>Queue Manager <span class="sub"><?php echo htmlspecialchars($setting["nama_instansi"]); ?></span></h1>
            </div>
        </div>
        <div class="header-right">
            <div class="date"><i class="far fa-calendar-alt"></i> <?= date("d M Y") ?></div>
            <div class="status">
                <span class="dot" id="statusDot"></span>
                <span id="statusText">Online</span>
            </div>
        </div>
    </header>

    <div class="main-layout">
        <div class="queue-grid" id="queueGrid"></div>

        <aside class="side-panel">
            <div class="panel-title"><i class="fas fa-microphone-alt"></i> Announcement</div>
            <textarea id="announcementText" placeholder="Type announcement..."></textarea>
            <button class="btn-announce" onclick="announceText()">
                <i class="fas fa-volume-up"></i> Broadcast
            </button>
            <hr class="divider">
            <div class="footer-text">Queue System v2.0</div>
        </aside>
    </div>

    <script>
        // =============================================
        // KONFIGURASI - HANYA 3 LOKET
        // =============================================
        const typeConfig = {
            'Loket Pendaftaran': { icon: 'fa-user-plus', cls: 'icon-pendaftaran', label: 'Pendaftaran' },
            'Loket Kasir': { icon: 'fa-money-bill-wave', cls: 'icon-kasir', label: 'Kasir' },
            'Loket Informasi': { icon: 'fa-info-circle', cls: 'icon-informasi', label: 'Informasi' }
        };

        let queueData = {};
        let isLoading = false;
        let loadInterval = null;
        let isFirstLoad = true;

        // =============================================
        // LOAD DATA
        // =============================================

        async function loadData() {
            if (isLoading) return;

            try {
                isLoading = true;
                
                if (isFirstLoad) {
                    document.getElementById('loadingOverlay').classList.add('active');
                }

                const res = await fetch('?ajax=getQueueStatus&_=' + Date.now());
                if (!res.ok) throw new Error('Network error');
                const data = await res.json();
                queueData = data;
                renderCards(data);
                setStatus(true);
                
                if (isFirstLoad) {
                    isFirstLoad = false;
                    document.getElementById('loadingOverlay').classList.remove('active');
                }
            } catch (e) {
                console.error('Load error:', e);
                setStatus(false);
                if (isFirstLoad) {
                    document.getElementById('loadingOverlay').classList.remove('active');
                }
                showToast('Connection error', 'error');
            } finally {
                isLoading = false;
            }
        }

        function renderCards(data) {
            const grid = document.getElementById('queueGrid');
            const fragment = document.createDocumentFragment();
            
            const types = Object.keys(typeConfig);

            types.forEach(type => {
                const d = data[type];
                if (!d) return;

                const cfg = typeConfig[type];
                const card = createCard(type, d, cfg);
                fragment.appendChild(card);
            });

            grid.innerHTML = '';
            grid.appendChild(fragment);
        }

        function createCard(type, data, config) {
            const card = document.createElement('div');
            card.className = 'queue-card';

            const isActive = data.current !== null;
            if (isActive) card.classList.add('active');

            const prefix = data.prefix || '?';
            const currentNum = data.current ? prefix + String(data.current).padStart(3, '0') : '—';
            const nextNum = (data.waiting_list && data.waiting_list.length > 0) ?
                prefix + String(data.waiting_list[0]).padStart(3, '0') : '—';

            const hasWaiting = data.waiting_list && data.waiting_list.length > 0;
            const remaining = data.remaining || 0;

            const currentClass = isActive ? 'current' : 'empty';
            const nextClass = hasWaiting ? 'current' : 'empty';

            let btns = '';

            if (isActive) {
                // Ada antrian yang sedang dipanggil
                btns += `
                    <button class="btn btn-ulangi" onclick="actionCall('ulangi','${type}','${data.current}')">
                        <i class="fas fa-redo"></i> Ulangi
                    </button>
                    <button class="btn btn-berikutnya" onclick="actionCall('berikutnya','${type}','${data.current}')">
                        <i class="fas fa-forward"></i> Berikutnya
                    </button>
                    <button class="btn btn-lewait" onclick="actionCall('lewait','${type}','${data.current}')">
                        <i class="fas fa-times"></i> Lewati
                    </button>
                `;
            } else if (hasWaiting) {
                // Ada antrian menunggu, tidak ada yang dipanggil
                const nextNo = data.waiting_list[0];
                btns += `
                    <button class="btn btn-play" onclick="actionCall('play','${type}','${nextNo}')">
                        <i class="fas fa-play"></i> Panggil
                    </button>
                `;
            } else {
                // Tidak ada antrian sama sekali
                btns = `
                    <button class="btn btn-waiting" disabled style="grid-column: 1 / -1;">
                        <i class="fas fa-minus-circle"></i> Tidak ada antrian
                    </button>
                `;
            }

            card.innerHTML = `
                <div class="card-top">
                    <div class="icon ${config.cls}"><i class="fas ${config.icon}"></i></div>
                    <span class="name">${config.label}</span>
                    <span class="prefix">${prefix}</span>
                </div>

                <div class="numbers">
                    <div class="num-box ${currentClass}">
                        <div class="label">${isActive ? 'Dipanggil' : 'Status'}</div>
                        <div class="value">${currentNum}</div>
                    </div>
                    <div class="num-box ${nextClass}">
                        <div class="label">${hasWaiting ? 'Selanjutnya' : 'Antrian'}</div>
                        <div class="value">${nextNum}</div>
                    </div>
                </div>

                <div class="remaining">
                    ${remaining > 0 ? 
                        `<i class="fas fa-users" style="margin-right:4px;color:#475569;"></i> <strong>${remaining}</strong> menunggu` : 
                        `<i class="fas fa-check-circle" style="margin-right:4px;color:#475569;"></i> ${isActive ? 'Menunggu aksi' : 'Tidak ada antrian'}`
                    }
                </div>

                <div class="actions">
                    ${btns}
                </div>
            `;

            return card;
        }

        // =============================================
        // AKSI - TANPA SUARA
        // =============================================

        async function actionCall(action, type, no = '') {
            if (isLoading) return;
            if (action === 'play' && !no) return;
            if (action === 'ulangi' && !no) return;
            if (action === 'berikutnya' && !no) return;
            if (action === 'lewait' && !no) return;

            try {
                isLoading = true;
                document.getElementById('loadingOverlay').classList.add('active');

                let url = `?ajax=1&${action}=1&type=${encodeURIComponent(type)}`;
                if (no) url += `&no=${encodeURIComponent(no)}`;

                const res = await fetch(url);
                const result = await res.json();

                if (result.status === 'success') {
                    const msg = {
                        'play': 'Memanggil antrian',
                        'ulangi': 'Mengulangi panggilan',
                        'berikutnya': 'Antrian selesai',
                        'lewait': 'Melewati antrian'
                    };
                    
                    showToast(msg[action] || 'Berhasil', 'success');
                    setTimeout(loadData, 600);
                } else {
                    showToast('Gagal', 'error');
                }
            } catch (e) {
                console.error('Action error:', e);
                showToast('Terjadi kesalahan', 'error');
            } finally {
                isLoading = false;
                document.getElementById('loadingOverlay').classList.remove('active');
            }
        }

        // =============================================
        // PENGUMUMAN - TANPA SUARA
        // =============================================

        function announceText() {
            const ta = document.getElementById('announcementText');
            const text = ta.value.trim();

            if (!text) {
                showToast('Masukkan teks pengumuman', 'error');
                return;
            }

            showToast('Pengumuman disampaikan', 'success');
            ta.value = '';
        }

        // =============================================
        // UTILITY
        // =============================================

        function setStatus(online) {
            const dot = document.getElementById('statusDot');
            const text = document.getElementById('statusText');
            if (online) {
                dot.className = 'dot';
                text.textContent = 'Online';
            } else {
                dot.className = 'dot offline';
                text.textContent = 'Offline';
            }
        }

        function showToast(msg, type = 'info') {
            const toast = document.getElementById('toast');
            toast.textContent = msg;
            toast.className = `toast ${type} show`;

            clearTimeout(toast._hide);
            toast._hide = setTimeout(() => {
                toast.classList.remove('show');
            }, 2500);
        }

        document.getElementById('announcementText').addEventListener('keydown', function(e) {
            if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                announceText();
            }
        });

        // =============================================
        // INIT
        // =============================================

        loadData();

        setTimeout(() => {
            loadInterval = setInterval(loadData, 3000);
        }, 1000);

        document.addEventListener('visibilitychange', () => {
            if (!document.hidden) {
                clearInterval(loadInterval);
                loadInterval = setInterval(loadData, 3000);
                loadData();
            } else {
                clearInterval(loadInterval);
                loadInterval = setInterval(loadData, 8000);
            }
        });

        console.log('Queue Manager ready - 3 loket (Pendaftaran, Kasir, Informasi)');
    </script>
</body>
</html>
