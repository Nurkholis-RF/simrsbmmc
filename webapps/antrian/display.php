<?php
require_once('../conf/conf.php');

header("Expires: Mon, 26 Jul 1997 05:00:00 GMT");
header("Last-Modified: " . gmdate("D, d M Y H:i:s") . " GMT");
header("Cache-Control: no-store, no-cache, must-revalidate");
header("Cache-Control: post-check=0, pre-check=0", false);
header("Pragma: no-cache");

date_default_timezone_set("Asia/Jakarta");
$tanggal = date("Y-m-d");

$typeMap = [
    'Loket Pendaftaran' => 'A',
    'Loket Kasir' => 'B',
    'Loket Informasi' => 'C'
];

if (isset($_GET['ajax']) && $_GET['ajax'] == 'getQueueStatus') {
    header('Content-Type: application/json');
    $queueStatus = [];

    foreach ($typeMap as $type => $prefix) {
        $currentQuery = "SELECT kd, noantrian, start_time FROM antrian_loket 
                        WHERE type='$type' AND postdate='$tanggal' 
                        AND status='Dipanggil' 
                        ORDER BY start_time DESC, kd DESC LIMIT 1";
        $currentResult = mysqli_fetch_array(bukaquery($currentQuery));
        $currentId = $currentResult ? (int)$currentResult['kd'] : null;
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
            'current_id' => $currentId,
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

$setting = mysqli_fetch_array(bukaquery("SELECT nama_instansi, alamat_instansi, kabupaten, propinsi, logo FROM setting"));
?>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
    <title>Display Antrian & Ketersediaan Kamar</title>
    
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    
    <style>
        :root {
            --primary: #4361ee;
            --secondary: #f72585;
            --accent1: #4cc9f0;
            --accent2: #7209b7;
            --accent3: #3a0ca3;
            --dark: #2b2d42;
            --light: #f8f9fa;
            --gray: #e9ecef;
            --dark-gray: #495057;
            --safe-area: 1.2vmin;
            
            --card-pendaftaran: #2a9d8f;
            --card-kasir: #457b9d;
            --card-informasi: #e67e22;
            
            --glass: rgba(255, 255, 255, 0.08);
            --glass-border: rgba(255, 255, 255, 0.15);
            --neon-blue: #00f3ff;
            --neon-purple: #b967ff;
            --neon-pink: #ff2a6d;
            --neon-orange: #ffa500;
            --neon-green: #00ff88;
        }
        
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }
        
        html, body {
            width: 100%;
            height: 100%;
            overflow: hidden;
            background: #f1f5f6;
            font-family: 'Poppins', sans-serif;
            color: var(--light);
            font-size: 2.2vmin;
            display: flex;
            flex-direction: column;
            padding: var(--safe-area);
            gap: var(--safe-area);
        }
        
        .bg-elements {
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            z-index: -1;
            overflow: hidden;
        }

        .floating-shape {
            position: absolute;
            border-radius: 50%;
            background: var(--neon-blue);
            opacity: 0.1;
        }

        .shape-1 {
            width: 300px;
            height: 300px;
            top: 10%;
            left: 5%;
        }
        .shape-2 {
            width: 200px;
            height: 200px;
            top: 60%;
            right: 10%;
            background: var(--neon-purple);
        }
        .shape-3 {
            width: 150px;
            height: 150px;
            bottom: 20%;
            left: 20%;
            background: var(--neon-pink);
        }

        .grid-lines {
            position: absolute;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background-color: transparent;
            background-size: 50px 50px;
            opacity: 0.3;
        }
        
        .header {
            background: var(--glass);
            backdrop-filter: blur(15px);
            -webkit-backdrop-filter: blur(15px);
            border: 1px solid var(--glass-border);
            color: white;
            padding: 1vmin 2vmin;
            display: flex;
            justify-content: space-between;
            align-items: center;
            box-shadow: 0 0.4vmin 1vmin rgba(0, 0, 0, 0.15);
            border-radius: 1vmin;
            flex-shrink: 0;
            position: relative;
            overflow: hidden;
            z-index: 1;
            height: 9vh;
        }
        
        .header::before {
            content: '';
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            height: 3px;
            background: var(--neon-blue);
            border-radius: 1vmin 1vmin 0 0;
            box-shadow: 0 0 10px var(--neon-blue);
        }
        
        .title-container {
            display: flex;
            flex-direction: column;
            justify-content: center;
        }
        
        .queue-title {
            font-size: 2.5vmin;
            font-weight: 700;
            text-align: left;
            line-height: 1.1;
            text-shadow: 0 2px 4px rgba(0,0,0,0.2);
            display: flex;
            align-items: center;
            gap: 8px;
        }
        
        .hospital-name {
            font-size: 1.8vmin;
            font-weight: 500;
            opacity: 0.95;
            text-align: left;
            max-width: 100%;
            white-space: nowrap;
            overflow: hidden;
            text-overflow: ellipsis;
        }
        
        .date-time-container {
            display: flex;
            flex-direction: column;
            align-items: flex-end;
        }
        
        .date {
            font-size: 1.5vmin;
            margin-bottom: 0.3vmin;
            opacity: 0.9;
        }
        
        .clock {
            background-color: rgba(255, 255, 255, 0.2);
            padding: 0.6vmin 1.2vmin;
            border-radius: 5vmin;
            font-weight: 600;
            font-size: 1.8vmin;
            backdrop-filter: blur(5px);
            border: 1px solid rgba(255,255,255,0.2);
            text-align: center;
        }
        
        .main-container {
            display: flex;
            flex: 1;
            gap: var(--safe-area);
            overflow: hidden;
            height: calc(100vh - 15vh);
        }
        
        .kamar-section {
            flex: 2.2;
            background: var(--glass);
            backdrop-filter: blur(15px);
            -webkit-backdrop-filter: blur(15px);
            border: 1px solid var(--glass-border);
            border-radius: 1vmin;
            padding: 1.5vmin;
            display: flex;
            flex-direction: column;
            overflow: hidden;
            min-width: 0;
            position: relative;
        }
        
        .kamar-section::before {
            content: '';
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            height: 3px;
            background: var(--neon-blue);
            border-radius: 1vmin 1vmin 0 0;
            box-shadow: 0 0 8px var(--neon-blue);
        }
        
        .kamar-header {
            display: flex;
            align-items: center;
            gap: 14px;
            margin-bottom: 1.5vmin;
            padding-bottom: 1vmin;
            border-bottom: 2px solid rgba(255,255,255,0.1);
            flex-shrink: 0;
        }
        
        .kamar-header h3 {
            color: white;
            font-size: 5vmin;
            font-weight: 800;
            letter-spacing: 2px;
            text-shadow: 0 0 20px rgba(76, 201, 240, 0.2);
        }
        
        .kamar-header i {
            color: var(--accent1);
            font-size: 5vmin;
            filter: drop-shadow(0 0 10px rgba(76, 201, 240, 0.3));
        }
        
        .kamar-iframe {
            flex: 1;
            border: none;
            border-radius: 0.8vmin;
            background: transparent;
            width: 100%;
            height: 100%;
        }
        
        .right-section {
            flex: 1.8;
            display: flex;
            flex-direction: column;
            gap: var(--safe-area);
            min-width: 0;
        }
        
        .current-queue {
            flex: 1.3;
            background: var(--glass);
            backdrop-filter: blur(15px);
            -webkit-backdrop-filter: blur(15px);
            border: 1px solid var(--glass-border);
            border-radius: 1vmin;
            box-shadow: 0 0.4vmin 1vmin rgba(0, 0, 0, 0.1);
            padding: 1.5vmin;
            display: flex;
            flex-direction: column;
            justify-content: center;
            align-items: center;
            text-align: center;
            position: relative;
            overflow: visible;
            min-height: 17vh;
            transition: all 0.3s ease;
        }

        .current-queue::before {
            content: '';
            position: absolute;
            top: -50%;
            left: -50%;
            width: 200%;
            height: 200%;
            background: transparent;
            z-index: -1;
        }

        .current-queue.calling {
            animation: pulseCall 1s ease 3;
            border-color: var(--neon-pink);
            box-shadow: 0 0 30px rgba(255, 42, 109, 0.3);
        }

        .current-queue.waiting {
            border-color: var(--accent1);
            box-shadow: 0 0 30px rgba(76, 201, 240, 0.2);
        }

        .current-queue.empty {
            border-color: var(--neon-green);
            box-shadow: 0 0 30px rgba(0, 255, 136, 0.15);
        }

        .current-queue.ulangi {
            animation: pulseUlangi 1s ease 3;
            border-color: var(--neon-orange);
            box-shadow: 0 0 30px rgba(255, 165, 0, 0.3);
        }

        @keyframes pulseCall {
            0%, 100% { transform: scale(1); }
            25% { transform: scale(1.02); background: rgba(255, 42, 109, 0.1); }
            50% { transform: scale(0.98); }
            75% { transform: scale(1.02); background: rgba(255, 42, 109, 0.1); }
        }

        @keyframes pulseUlangi {
            0%, 100% { transform: scale(1); }
            25% { transform: scale(1.02); background: rgba(255, 165, 0, 0.1); }
            50% { transform: scale(0.98); }
            75% { transform: scale(1.02); background: rgba(255, 165, 0, 0.1); }
        }

        #nomor {
            flex: 1;
            display: flex;
            flex-direction: column;
            justify-content: center;
            width: 100%;
            z-index: 1;
            padding: 0.5vmin;
            overflow: visible;
        }

        .queue-number {
            font-size: 11vmin;
            font-weight: 800;
            color: var(--secondary);
            line-height: 1;
            margin: 0.5vmin 0;
            text-shadow: 0 2px 4px rgba(0,0,0,0.1);
            word-break: break-word;
            font-family: 'Bungee', cursive;
        }

        .queue-number.animate-call {
            animation: numberPop 0.6s ease;
        }

        .queue-number.empty {
            color: var(--neon-green);
            font-size: 6vmin;
        }

        @keyframes numberPop {
            0% { transform: scale(0.5); opacity: 0; }
            50% { transform: scale(1.3); color: var(--neon-pink); }
            70% { transform: scale(0.9); }
            100% { transform: scale(1); opacity: 1; }
        }

        .queue-detail {
            font-size: 1.8vmin;
            color: rgba(255, 255, 255, 0.8);
            margin-bottom: 0.3vmin;
            max-width: 100%;
            padding: 0 1vmin;
        }

        .patient-name {
            font-size: 2.3vmin;
            font-weight: 600;
            margin-top: 0.5vmin;
            max-width: 100%;
            padding: 0 1vmin;
            color: white;
        }
        
        .queue-location {
            font-size: 2vmin;
            font-weight: 600;
            color: var(--accent1);
            margin-top: 0.2vmin;
            text-shadow: 0 2px 4px rgba(0,0,0,0.3);
        }

        .queue-status-badge {
            display: inline-block;
            color: white;
            padding: 0.3vmin 1.8vmin;
            border-radius: 5vmin;
            font-size: 1.6vmin;
            font-weight: 700;
            margin-top: 0.3vmin;
            text-shadow: 0 1px 3px rgba(0,0,0,0.3);
        }

        .queue-status-badge.calling {
            background: var(--neon-pink);
            animation: blinkBadge 1s ease infinite;
        }

        .queue-status-badge.waiting {
            background: var(--accent1);
        }

        .queue-status-badge.empty {
            background: var(--neon-green);
        }

        .queue-status-badge.ulangi {
            background: var(--neon-orange);
            animation: blinkUlangi 0.8s ease infinite;
        }

        @keyframes blinkBadge {
            0%, 100% { opacity: 1; }
            50% { opacity: 0.5; }
        }

        @keyframes blinkUlangi {
            0%, 100% { opacity: 1; }
            50% { opacity: 0.5; transform: scale(1.05); }
        }
        
        .queue-list-container {
            flex: 1.2;
            background: var(--glass);
            backdrop-filter: blur(15px);
            -webkit-backdrop-filter: blur(15px);
            border: 1px solid var(--glass-border);
            border-radius: 1vmin;
            box-shadow: 0 0.4vmin 1vmin rgba(0, 0, 0, 0.1);
            padding: 1.2vmin;
            overflow: hidden;
            position: relative;
            max-width: 100%;
        }
        
        .queue-list-container::before {
            content: '';
            position: absolute;
            top: 0;
            right: 0;
            width: 80px;
            height: 80px;
            background: var(--neon-purple);
            opacity: 0.1;
            border-radius: 50%;
        }
        
        .queue-list-header {
            display: flex;
            align-items: center;
            gap: 8px;
            margin-bottom: 1vmin;
            padding-bottom: 0.6vmin;
            border-bottom: 2px solid rgba(255,255,255,0.1);
            flex-shrink: 0;
        }
        
        .queue-list-header h3 {
            color: white;
            font-size: 1.6vmin;
            font-weight: 700;
        }
        
        .queue-list-header i {
            color: var(--accent1);
            font-size: 1.3vmin;
        }
        
        .queue-grid {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 0.8vmin;
            height: calc(100% - 4vmin);
            overflow-y: auto;
            padding: 0.2vmin;
            position: relative;
            z-index: 1;
            width: 100%;
            max-width: 100%;
            margin: 0 auto;
        }
        
        .queue-grid::-webkit-scrollbar { width: 3px; }
        .queue-grid::-webkit-scrollbar-track { background: rgba(255,255,255,0.1); border-radius: 10px; }
        .queue-grid::-webkit-scrollbar-thumb { background: var(--accent1); border-radius: 10px; }
        
        .queue-card {
            border-radius: 0.6vmin;
            padding: 0;
            box-shadow: 0 0.3vmin 0.6vmin rgba(0,0,0,0.1);
            transition: transform 0.3s, box-shadow 0.3s;
            position: relative;
            overflow: hidden;
            color: var(--text-light);
            border: 1px solid rgba(255,255,255,0.2);
            display: flex;
            flex-direction: column;
            min-height: 10vmin;
            text-align: center;
            width: 100%;
        }
        
        .queue-card.calling-card {
            border: 2px solid var(--neon-pink) !important;
            transform: scale(1.02);
            box-shadow: 0 0 20px rgba(255, 42, 109, 0.3);
        }
        
        .queue-card.completed-card {
            border: 2px solid var(--neon-green) !important;
            opacity: 0.8;
        }

        .queue-card.completed-card .queue-ticket {
            color: var(--neon-green) !important;
        }

        .queue-card.completed-card .queue-status {
            color: rgba(255, 255, 255, 0.7) !important;
        }
        
        .queue-card-header {
            font-family: 'Poppins', sans-serif;
            font-weight: 700;
            font-size: 1.1vmin;
            text-transform: uppercase;
            letter-spacing: 0.3px;
            background: rgba(0, 0, 0, 0.2);
            padding: 0.4vmin 0.3vmin;
            border-bottom: 1px solid rgba(255, 255, 255, 0.3);
            text-shadow: 0 1px 3px rgba(0,0,0,0.8);
            line-height: 1.1;
            min-height: 3vmin;
            display: flex;
            align-items: center;
            justify-content: center;
            color: white;
            gap: 4px;
            font-size: 1.1vmin;
        }
        
        .queue-card-body {
            padding: 0.4vmin 0.3vmin;
            flex: 1;
            display: flex;
            flex-direction: column;
            justify-content: center;
            align-items: center;
            gap: 0.2vmin;
        }
        
        .queue-ticket {
            display: flex;
            align-items: center;
            justify-content: center;
            background-color: rgba(255, 255, 255, 0.95);
            color: #212529;
            padding: 0.5vmin 1.2vmin;
            border-radius: 0.8vmin;
            font-weight: 800;
            font-size: 2.2vmin;
            box-shadow: 0 0.2vmin 0.4vmin rgba(0,0,0,0.2);
            border: 1px solid rgba(255,255,255,0.5);
            margin-top: 0.1vmin;
            text-shadow: none;
            width: 12vmin;
            height: 4.5vmin;
            line-height: 1;
            display: flex;
            align-items: center;
            justify-content: center;
        }
        
        .queue-status {
            font-size: 0.9vmin;
            font-weight: 500;
            color: rgba(255,255,255,0.9);
            text-shadow: 0 1px 3px rgba(0,0,0,0.8);
            margin-top: 0.1vmin;
        }
        
        .queue-card:nth-child(1) { background: var(--card-pendaftaran); }
        .queue-card:nth-child(2) { background: var(--card-kasir); }
        .queue-card:nth-child(3) { background: var(--card-informasi); }
        
        .queue-card:nth-child(1) .queue-ticket { color: var(--card-pendaftaran); }
        .queue-card:nth-child(2) .queue-ticket { color: var(--card-kasir); }
        .queue-card:nth-child(3) .queue-ticket { color: var(--card-informasi); }
        
        .footer {
            background: var(--glass);
            backdrop-filter: blur(15px);
            -webkit-backdrop-filter: blur(15px);
            border: 1px solid var(--glass-border);
            color: white;
            padding: 0.6vmin 2vmin;
            border-radius: 1vmin;
            flex-shrink: 0;
            box-shadow: 0 -0.2vmin 0.5vmin rgba(0,0,0,0.1);
            position: relative;
            overflow: hidden;
            height: 5vh;
            display: flex;
            align-items: center;
            max-width: 100%;
        }
        
        .footer::before {
            content: '';
            position: absolute;
            bottom: 0;
            left: 0;
            right: 0;
            height: 2px;
            background: var(--neon-blue);
            border-radius: 0 0 1vmin 1vmin;
            box-shadow: 0 0 6px var(--neon-blue);
        }
        
        .footer-container {
            display: flex;
            align-items: center;
            justify-content: space-between;
            overflow: hidden;
            height: 100%;
            width: 100%;
        }
        
        .footer-marquee {
            flex: 1;
            overflow: hidden;
            white-space: nowrap;
            mask-image: none;
            -webkit-mask-image: none;
            height: 100%;
            display: flex;
            align-items: center;
        }
        
        .footer-marquee marquee {
            font-size: 1.6vmin;
            font-weight: 400;
            color: rgba(255,255,255,0.8);
        }
        
        .footer-credit {
            white-space: nowrap;
            font-weight: 400;
            font-size: 1.2vmin;
            padding-left: 1.5vmin;
            flex-shrink: 0;
            color: rgba(255,255,255,0.6);
        }

        .sound-indicator {
            position: fixed;
            top: 20px;
            right: 20px;
            background: rgba(255, 42, 109, 0.9);
            color: white;
            padding: 12px 24px;
            border-radius: 30px;
            font-weight: 700;
            font-size: 1.8vmin;
            animation: flashSound 0.5s ease 3;
            display: none;
            z-index: 1000;
            box-shadow: 0 0 30px rgba(255, 42, 109, 0.5);
            border: 2px solid rgba(255,255,255,0.3);
            backdrop-filter: blur(10px);
            align-items: center;
            gap: 10px;
        }

        .sound-indicator i {
            font-size: 2.5vmin;
            animation: soundWave 0.5s ease infinite alternate;
        }

        @keyframes soundWave {
            0% { transform: scale(1); }
            100% { transform: scale(1.3); }
        }

        @keyframes flashSound {
            0%, 100% { opacity: 1; transform: scale(1); }
            25% { opacity: 0.7; transform: scale(1.05); }
            50% { opacity: 1; transform: scale(0.95); }
            75% { opacity: 0.7; transform: scale(1.05); }
        }

        .sound-indicator.active {
            display: flex;
        }

        .sound-unlock {
            display: none;
            position: fixed;
            top: 20px;
            right: 20px;
            z-index: 1001;
            width: 32px;
            height: 32px;
            padding: 0;
            border: 1px solid rgba(255, 255, 255, 0.55);
            border-radius: 50%;
            background: #008f4c;
            color: #fff;
            font-size: 14px;
            cursor: pointer;
            opacity: 0.78;
        }

        .sound-unlock:hover,
        .sound-unlock:focus-visible {
            opacity: 1;
            outline: 2px solid #fff;
            outline-offset: 2px;
        }

        .sound-unlock.active {
            display: block;
        }

        @media (max-width: 1024px) {
            .main-container { flex-direction: column; }
            .kamar-section { max-height: 35vh; flex: none; }
            .right-section { flex: 1; }
            .queue-grid { grid-template-columns: repeat(3, 1fr); }
            .queue-number { font-size: 9vmin; }
            .kamar-header h3 { font-size: 3.5vmin; }
            .kamar-header i { font-size: 3.5vmin; }
        }
        
        @media (max-width: 768px) {
            :root { --safe-area: 1vmin; }
            .queue-grid { grid-template-columns: repeat(2, 1fr); }
            .kamar-section { max-height: 30vh; }
            .queue-number { font-size: 7vmin; }
            .sound-indicator { font-size: 2.5vmin; padding: 8px 16px; }
            .kamar-header h3 { font-size: 2.8vmin; }
            .kamar-header i { font-size: 2.8vmin; }
        }
        
        @media (min-width: 1200px) {
            .queue-grid { grid-template-columns: repeat(3, 1fr); }
        }
        
        .pulse { animation: pulse 2s infinite; }
        @keyframes pulse { 0% { transform: scale(1); } 50% { transform: scale(1.03); } 100% { transform: scale(1); } }
        
        .loading-overlay {
            position: fixed;
            top: 0;
            left: 0;
            right: 0;
            bottom: 0;
            background: rgba(15, 23, 42, 0.95);
            display: flex;
            align-items: center;
            justify-content: center;
            z-index: 9999;
            opacity: 0;
            pointer-events: none;
            transition: opacity 0.5s ease;
        }
        .loading-overlay.active { opacity: 1; pointer-events: all; }
        .loading-spinner {
            width: 70px;
            height: 70px;
            border: 6px solid rgba(255, 255, 255, 0.2);
            border-top-color: var(--neon-blue);
            border-radius: 50%;
            animation: spin 1.5s ease-in-out infinite;
        }
        @keyframes spin { to { transform: rotate(360deg); } }

        :root {
            --primary: #00a859;
            --secondary: #123f68;
            --accent1: #00a859;
            --accent2: #315c7e;
            --accent3: #123f68;
            --dark: #18364d;
            --light: #25333c;
            --gray: #e6edf0;
            --dark-gray: #53636d;
            --card-pendaftaran: #e8f0f5;
            --card-kasir: #e8f2eb;
            --card-informasi: #edf1ee;
            --glass: #ffffff;
            --glass-border: #d9e2e5;
            --neon-blue: #315c7e;
            --neon-purple: #315c7e;
            --neon-pink: #123f68;
            --neon-orange: #00a859;
            --neon-green: #00a859;
        }

        html, body {
            background: #f1f5f6;
            color: #25333c;
            font-family: Arial, Helvetica, sans-serif;
        }

        .bg-elements,
        .header::before,
        .kamar-section::before,
        .current-queue::before,
        .queue-list-container::before,
        .footer::before {
            display: none;
        }

        .header,
        .footer {
            background: #fff;
            border: 1px solid #d9e2e5;
            border-radius: 10px;
            box-shadow: none;
            backdrop-filter: none;
            -webkit-backdrop-filter: none;
        }

        .header {
            color: #fff;
            background: #123f68;
            border-color: #123f68;
            border-top: 4px solid #00a859;
        }

        .queue-title {
            color: #fff;
            font-size: 2.2vmin;
            font-weight: 700;
            letter-spacing: 0.02em;
            text-shadow: none;
        }

        .hospital-name,
        .date,
        .footer-marquee marquee {
            color: #e0eaf0;
            opacity: 1;
        }

        .clock {
            background: #1b5675;
            border: 1px solid #315c7e;
            border-radius: 6px;
            color: #fff;
            backdrop-filter: none;
        }

        .kamar-header,
        .queue-list-header {
            border-bottom: 1px solid #dce6e9;
        }

        .kamar-header h3 {
            color: #fff;
            font-size: 2vmin;
            font-weight: 700;
            letter-spacing: 0.04em;
            text-shadow: none;
        }

        .kamar-section {
            background: #123f68;
            border: 1px solid #123f68;
            border-left: 6px solid #00a859;
            border-radius: 10px;
            box-shadow: none;
            backdrop-filter: none;
            -webkit-backdrop-filter: none;
        }

        .kamar-header {
            background: transparent;
            border: 0;
            border-left: 3px solid #00a859;
            border-bottom: 1px solid #315c7e;
            border-radius: 0;
            margin-bottom: 1.2vmin;
            padding: 0.5vmin 0 0.8vmin 1vmin;
        }

        .current-queue,
        .queue-list-container {
            background: #00a859;
            border: 1px solid #00a859;
            border-radius: 10px;
            box-shadow: none;
            backdrop-filter: none;
            -webkit-backdrop-filter: none;
        }

        .queue-list-container {
            background: #00a859;
            border-color: #00a859;
            box-shadow: none;
        }

        .kamar-iframe {
            background: transparent;
        }

        .kamar-header,
        .queue-list-header {
            border-bottom: 1px solid #00a859;
        }

        .current-queue,
        .queue-list-container {
            transition: border-color 0.2s ease;
        }

        .current-queue.calling,
        .current-queue.waiting,
        .current-queue.empty,
        .current-queue.ulangi {
            border-color: #00a859;
            box-shadow: none;
            animation: none;
        }

        .queue-number,
        .queue-number.empty {
            color: #fff;
            font-family: Arial, Helvetica, sans-serif;
            font-size: 14vmin;
            font-weight: 700;
            text-shadow: none;
        }

        .queue-number.empty {
            color: #c7d6df;
            font-size: 6vmin;
        }

        .queue-number.animate-call {
            animation: numberPop 0.35s ease;
        }

        @keyframes numberPop {
            from { opacity: 0.55; transform: translateY(4px); }
            to { opacity: 1; transform: translateY(0); }
        }

        .pulse {
            animation: none;
        }

        .queue-detail {
            color: #c7d6df;
        }

        .patient-name {
            color: #fff;
        }

        .queue-location {
            color: #d6e6dc;
            text-shadow: none;
        }

        .queue-status-badge {
            border-radius: 5px;
            text-shadow: none;
        }

        .queue-status-badge.calling {
            background: transparent;
            animation: none;
        }

        .queue-status-badge.waiting {
            background: #00a859;
        }

        .queue-status-badge.empty {
            background: #64776b;
        }

        .queue-status-badge.ulangi {
            background: #315c7e;
            animation: none;
        }

        .queue-list-header h3 {
            color: #fff;
        }

        .queue-list-header {
            border-bottom-color: #00a859;
        }

        .queue-grid::-webkit-scrollbar-track {
            background: #e6f4ec;
        }

        .queue-grid::-webkit-scrollbar-thumb {
            background: #00a859;
        }

        .queue-card {
            background: #edf3ef;
            border: 1px solid #d9e2e5;
            border-radius: 6px;
            box-shadow: none;
            color: #34434b;
        }

        .queue-card.calling-card {
            border: 2px solid #00a859 !important;
            transform: none;
            box-shadow: none;
        }

        .queue-card.completed-card {
            border: 1px solid #d9e2e5 !important;
            opacity: 1;
        }

        .queue-card.completed-card .queue-ticket {
            color: #fff !important;
        }

        .queue-card.completed-card .queue-status {
            color: #68777d !important;
        }

        .queue-card-header {
            background: #008f4c;
            border-bottom: 1px solid #007a40;
            box-shadow: none;
            color: #fff;
            font-family: Arial, Helvetica, sans-serif;
            font-size: 1.2vmin;
            text-shadow: none;
        }

        .queue-ticket {
            background: #008f4c;
            border: 1px solid #007a40;
            border-radius: 6px;
            box-shadow: none;
            font-family: Arial, Helvetica, sans-serif;
            color: #fff !important;
            font-size: 2.6vmin;
        }

        .queue-status {
            color: #586970;
            text-shadow: none;
        }

        .queue-card:nth-child(1),
        .queue-card:nth-child(2),
        .queue-card:nth-child(3) {
            background: #edf3ef;
        }

        .footer {
            background: #123f68;
            border-color: #123f68;
            border-bottom: 4px solid #00a859;
            box-shadow: none;
            color: #fff;
        }

        .footer-marquee {
            mask-image: none;
            -webkit-mask-image: none;
        }

        .footer-marquee marquee {
            color: #fff;
        }

        .footer-credit {
            color: #c7d6df;
        }

        .sound-indicator {
            background: #00a859;
            border: 1px solid #00a859;
            border-radius: 8px;
            box-shadow: none;
            backdrop-filter: none;
        }

        .loading-overlay {
            background: #f1f5f6;
        }

        .loading-spinner {
            border-color: #d9e2e5;
            border-top-color: #00a859;
        }

        .queue-list-header i,
        .queue-card-header i,
        .queue-status i,
        .queue-location > i,
        .clock i {
            display: none;
        }

        .kamar-header i {
            display: inline-block;
            color: #fff;
        }

        @media (max-width: 1024px) {
            .queue-number { font-size: 12vmin; }
            .kamar-header h3 { font-size: 3.5vmin; }
        }

        @media (max-width: 768px) {
            .queue-number { font-size: 10vmin; }
            .kamar-header h3 { font-size: 2.8vmin; }
        }

        @media (prefers-reduced-motion: reduce) {
            *,
            *::before,
            *::after {
                animation-duration: 0.01ms !important;
                animation-iteration-count: 1 !important;
                scroll-behavior: auto !important;
                transition-duration: 0.01ms !important;
            }
        }
    </style>
</head>
<body>
    <div class="bg-elements">
        <div class="floating-shape shape-1"></div>
        <div class="floating-shape shape-2"></div>
        <div class="floating-shape shape-3"></div>
        <div class="grid-lines"></div>
    </div>

    <div class="loading-overlay" id="loadingOverlay">
        <div class="loading-spinner"></div>
    </div>

    <div class="sound-indicator" id="soundIndicator">
        <i class="fas fa-volume-up"></i>
        <span>Panggilan Baru</span>
    </div>
    <button class="sound-unlock" id="soundUnlock" type="button"
            title="Klik untuk mengaktifkan suara panggilan" aria-label="Aktifkan suara panggilan">
        <i class="fas fa-volume-up" aria-hidden="true"></i>
    </button>

    <header class="header">
        <div class="title-container">
            <div class="queue-title">DISPLAY ANTRIAN & KETERSEDIAAN KAMAR</div>
            <div class="hospital-name"><?php echo $setting['nama_instansi']; ?></div>
        </div>
        <div class="date-time-container">
            <div class="date" id="dateDisplay">-</div>
            <div class="clock" id="clock"><i class="far fa-clock"></i> -</div>
        </div>
    </header>

    <div class="main-container">
        <section class="kamar-section">
            <div class="kamar-header">
                <i class="fas fa-bed"></i>
                <h3>KETERSEDIAAN KAMAR RANAP</h3>
            </div>
            <iframe src="display-kamar.php" class="kamar-iframe" id="kamarIframe"></iframe>
        </section>

        <div class="right-section">
            <section class="current-queue" id="currentQueue">
                <div id="nomor">
                    <div class="queue-detail">Nomor Antrian</div>
                    <div class="queue-number pulse">-</div>
                    <div class="patient-name">Loket Pendaftaran</div>
                    <div class="queue-location">
                        <i class="fas fa-arrow-right"></i> 
                        <span class="queue-status-badge waiting">MENUNGGU PANGGILAN</span>
                    </div>
                </div>
            </section>
            
            <section class="queue-list-container">
                <div class="queue-list-header">
                    <i class="fas fa-list"></i>
                    <h3>DAFTAR ANTRIAN AKTIF</h3>
                </div>
                <div class="queue-grid" id="queueGrid"></div>
            </section>
        </div>
    </div>

    <footer class="footer">
        <div class="footer-container">
            <div class="footer-marquee">
                <marquee behavior="scroll" direction="left">
                    Selamat datang di <?php echo $setting['nama_instansi']; ?> | Kesehatan Anda Awal persaudaraan kita
                </marquee>
            </div>
            <div class="footer-credit">2026 IT BMMC</div>
        </div>
    </footer>

    <script>
        var POLL_INTERVAL = 2000;
        var API_ENDPOINT = 'display.php?ajax=getQueueStatus';
        var SOUND_FILE_URL = 'suara/Airport_Bell.wav';
        var SOUND_CLOSING_URL = 'suara/close.wav';

        var typeConfig = {
            'Loket Pendaftaran': { icon: 'fas fa-user-plus', location: 'Loket Pendaftaran', prefix: 'A' },
            'Loket Kasir': { icon: 'fas fa-money-bill-wave', location: 'Loket Kasir', prefix: 'B' },
            'Loket Informasi': { icon: 'fas fa-info-circle', location: 'Loket Informasi', prefix: 'C' }
        };

        var sortedTypes = ['Loket Pendaftaran', 'Loket Kasir', 'Loket Informasi'];

        var lastQueueNumber = '';
        var lastStartTime = '';
        var soundEnabled = true;
        var pendingCallAnnouncement = null;
        var isPlayingSound = false;
        var speechSynthesisReady = false;
        var isProcessingCall = false;
        var previousCallingState = false;

        function numberToText(number) {
            var numStr = String(number).replace(/[^0-9]/g, '');
            if (numStr === '') return number;
            
            var num = parseInt(numStr, 10);
            if (isNaN(num)) return number;
            
            var satuan = ['', 'satu', 'dua', 'tiga', 'empat', 'lima', 'enam', 'tujuh', 'delapan', 'sembilan'];
            var belasan = ['sepuluh', 'sebelas', 'dua belas', 'tiga belas', 'empat belas', 'lima belas', 'enam belas', 'tujuh belas', 'delapan belas', 'sembilan belas'];
            var puluhan = ['', '', 'dua puluh', 'tiga puluh', 'empat puluh', 'lima puluh', 'enam puluh', 'tujuh puluh', 'delapan puluh', 'sembilan puluh'];
            
            function convert(n) {
                if (n === 0) return 'nol';
                if (n < 10) return satuan[n];
                if (n < 20) return belasan[n - 10];
                if (n < 100) {
                    var puluh = Math.floor(n / 10);
                    var sisa = n % 10;
                    if (sisa === 0) return puluhan[puluh];
                    return puluhan[puluh] + ' ' + satuan[sisa];
                }
                if (n < 1000) {
                    var ratus = Math.floor(n / 100);
                    var sisa = n % 100;
                    var ratusText = ratus === 1 ? 'seratus' : satuan[ratus] + ' ratus';
                    if (sisa === 0) return ratusText;
                    return ratusText + ' ' + convert(sisa);
                }
                if (n < 1000000) {
                    var ribu = Math.floor(n / 1000);
                    var sisa = n % 1000;
                    var ribuText = ribu === 1 ? 'seribu' : convert(ribu) + ' ribu';
                    if (sisa === 0) return ribuText;
                    return ribuText + ' ' + convert(sisa);
                }
                return String(n);
            }
            
            return convert(num);
        }

        function playNotificationSound(number, location) {
            if (!soundEnabled) return;
            if (isPlayingSound) return;
            
            isPlayingSound = true;
            
            try {
                showSoundIndicator();
                playBeepSound(number, location);
            } catch (e) {
                console.log('Sound error:', e);
            }
        }

        function playBeepSound(number, location) {
            try {
                var audio = new Audio(SOUND_FILE_URL);
                audio.volume = 0.8;
                
                audio.play().then(function() {
                    pendingCallAnnouncement = null;
                    document.getElementById('soundUnlock').classList.remove('active');
                    setTimeout(function() {
                        isPlayingSound = false;
                        performSpeak(number, location);
                    }, audio.duration * 1000 || 1500);
                }).catch(function(error) {
                    console.log('Error playing sound file:', error);
                    isPlayingSound = false;
                    if (error.name === 'NotAllowedError') {
                        pendingCallAnnouncement = { number: number, location: location };
                        document.getElementById('soundUnlock').classList.add('active');
                        isProcessingCall = false;
                        return;
                    }
                    performSpeak(number, location);
                });

            } catch(e) {
                console.log('Sound error:', e);
                isPlayingSound = false;
                performSpeak(number, location);
            }
        }

        function unlockSound() {
            var unlockButton = document.getElementById('soundUnlock');
            unlockButton.classList.remove('active');

            if (pendingCallAnnouncement) {
                var pending = pendingCallAnnouncement;
                pendingCallAnnouncement = null;
                playNotificationSound(pending.number, pending.location);
            }
        }

        function playClosingSound() {
            if (!soundEnabled) return;
            if (isPlayingSound) return;
            
            isPlayingSound = true;
            
            try {
                playClosingBeepSound();
            } catch (e) {
                console.log('Closing sound error:', e);
            }
        }

        function playClosingBeepSound() {
            try {
                var audio = new Audio(SOUND_CLOSING_URL);
                audio.volume = 0.8;
                
                audio.play().then(function() {
                    setTimeout(function() {
                        isPlayingSound = false;
                    }, audio.duration * 1000 || 1500);
                }).catch(function(error) {
                    console.log('Error playing closing sound file:', error);
                    isPlayingSound = false;
                });

            } catch(e) {
                console.log('Closing sound error:', e);
                isPlayingSound = false;
            }
        }

        function performSpeak(number, location) {
            try {
                window.speechSynthesis.cancel();

                if (!speechSynthesisReady) {
                    var voices = window.speechSynthesis.getVoices();
                    if (voices.length === 0) {
                        window.speechSynthesis.addEventListener('voiceschanged', function handler() {
                            window.speechSynthesis.removeEventListener('voiceschanged', handler);
                            speechSynthesisReady = true;
                            performSpeak(number, location);
                        });
                        return;
                    }
                    speechSynthesisReady = true;
                }

                var prefix = String(number).replace(/[0-9]/g, '');
                var numPart = String(number).replace(/[^0-9]/g, '');
                var numberText = numberToText(numPart);
                var spokenPrefix = prefix.split('').join(' ');
                var fullText = 'Nomor antrian ' + spokenPrefix + ' ' + numberText + ', silahkan menuju ke ' + location;

                console.log('TTS:', fullText);

                var utterance = new SpeechSynthesisUtterance();
                utterance.text = fullText;
                utterance.lang = 'id-ID';
                utterance.rate = 0.85;
                utterance.pitch = 1;
                utterance.volume = 0.9;

                var voices = window.speechSynthesis.getVoices();
                var indonesianVoice = voices.find(function(voice) {
                    return voice.lang.includes('id') || voice.lang.includes('ind') || voice.lang.includes('id-ID');
                });
                if (indonesianVoice) {
                    utterance.voice = indonesianVoice;
                }

                utterance.onend = function() {
                    isProcessingCall = false;
                };

                utterance.onerror = function() {
                    isProcessingCall = false;
                };

                window.speechSynthesis.speak(utterance);

            } catch(e) {
                console.log('TTS error:', e);
                isProcessingCall = false;
            }
        }

        function showSoundIndicator() {
            var indicator = document.getElementById('soundIndicator');
            indicator.classList.add('active');
            
            indicator.style.animation = 'none';
            setTimeout(function() {
                indicator.style.animation = 'flashSound 0.5s ease 3';
            }, 10);
            
            clearTimeout(indicator._timeout);
            indicator._timeout = setTimeout(function() {
                indicator.classList.remove('active');
            }, 3000);
        }

        function updateDateTime() {
            var now = new Date();
            var days = ['MINGGU', 'SENIN', 'SELASA', 'RABU', 'KAMIS', 'JUMAT', 'SABTU'];
            var months = ['Januari', 'Februari', 'Maret', 'April', 'Mei', 'Juni', 'Juli', 'Agustus', 'September', 'Oktober', 'November', 'Desember'];
            
            document.getElementById('dateDisplay').textContent = 
                days[now.getDay()] + ', ' + now.getDate() + ' ' + months[now.getMonth()] + ' ' + now.getFullYear();
            document.getElementById('clock').innerHTML = 
                '<i class="far fa-clock"></i> ' + String(now.getHours()).padStart(2,'0') + ':' + String(now.getMinutes()).padStart(2,'0') + ':' + String(now.getSeconds()).padStart(2,'0');
        }

        async function fetchQueueData() {
            try {
                var url = 'display.php?ajax=getQueueStatus&_=' + Date.now();
                var response = await fetch(url);
                if (!response.ok) throw new Error('Network response failed');
                var data = await response.json();
                console.log('Queue Data:', data);
                return data;
            } catch (error) {
                console.error('Error fetching queue data:', error);
                return null;
            }
        }

        function updateCurrentQueueDisplay(queueData) {
            var container = document.getElementById('nomor');
            var queueSection = document.getElementById('currentQueue');
            
            queueSection.classList.remove('calling', 'waiting', 'empty', 'ulangi');
            queueSection.style.borderColor = '';
            queueSection.style.boxShadow = '';
            
            var callingData = null;
            var callingType = null;
            var callingNumber = null;
            var currentStartTime = '';
            var currentCallId = -1;

            for (var type in queueData) {
                if (queueData.hasOwnProperty(type)) {
                    var data = queueData[type];
                    if (data.current && typeConfig[type]) {
                        var startTime = data.start_time || '';
                        var callId = Number(data.current_id) || 0;
                        var isNewerCall = !callingData
                                || startTime > currentStartTime
                                || (startTime === currentStartTime && callId > currentCallId);
                        if (!isNewerCall) {
                            continue;
                        }
                        callingData = data;
                        callingType = type;
                        callingNumber = data.prefix + data.current;
                        currentStartTime = startTime;
                        currentCallId = callId;
                    }
                }
            }

            var currentCallingState = (callingData && callingType) ? true : false;

            if (previousCallingState && !currentCallingState) {
                console.log('Panggilan selesai, memutar closing sound');
                setTimeout(function() {
                    playClosingSound();
                }, 300);
            }

            if (callingData && callingType) {
                var config = typeConfig[callingType];
                var formattedNumber = callingNumber;
                var locationName = config ? config.location : callingType;
                var isUlangi = false;
                
                if (lastQueueNumber === formattedNumber && lastStartTime !== currentStartTime) {
                    isUlangi = true;
                }
                
                if (isUlangi) {
                    queueSection.classList.add('ulangi');
                    queueSection.style.borderColor = '#00a859';
                    queueSection.style.boxShadow = 'none';
                } else {
                    queueSection.classList.add('calling');
                }
                
                var badgeText = isUlangi ? 'ULANGI PANGGILAN' : 'SEDANG DIPANGGIL';
                var badgeClass = isUlangi ? 'ulangi' : 'calling';
                
                container.innerHTML = `
                    <div class="queue-detail">Nomor Antrian</div>
                    <div class="queue-number pulse animate-call">${formattedNumber}</div>
                    <div class="patient-name">${locationName}</div>
                    <div class="queue-location">
                        <i class="fas fa-${isUlangi ? 'redo' : 'arrow-right'}"></i> 
                        <span class="queue-status-badge ${badgeClass}">${badgeText}</span>
                        ${isUlangi ? '<span style="font-size:1.2vmin; color: #315c7e; margin-left:8px;">(Pengulangan)</span>' : ''}
                    </div>
                `;
                
                if ((lastQueueNumber !== formattedNumber || isUlangi) && !isProcessingCall) {
                    isProcessingCall = true;
                    lastQueueNumber = formattedNumber;
                    lastStartTime = currentStartTime;
                    
                    console.log('Panggilan:', formattedNumber, '->', locationName);
                    
                    setTimeout(function() {
                        playNotificationSound(formattedNumber, locationName);
                    }, 200);
                }
                
            } else {
                var firstWaiting = null;
                var firstWaitingType = null;
                var totalWaiting = 0;
                
                for (var type in queueData) {
                    if (queueData.hasOwnProperty(type)) {
                        var data = queueData[type];
                        totalWaiting += data.waiting_list ? data.waiting_list.length : 0;
                        if (data.waiting_list && data.waiting_list.length > 0 && !firstWaiting) {
                            firstWaiting = data.waiting_list[0];
                            firstWaitingType = type;
                        }
                    }
                }
                
                lastQueueNumber = '';
                lastStartTime = '';
                isProcessingCall = false;
                
                if (firstWaiting && firstWaitingType) {
                    var config = typeConfig[firstWaitingType];
                    var formattedNumber = config.prefix + firstWaiting;
                    
                    queueSection.classList.add('waiting');
                    
                    container.innerHTML = `
                        <div class="queue-detail">Antrian Selanjutnya</div>
                        <div class="queue-number pulse">${formattedNumber}</div>
                        <div class="patient-name">${config ? config.location : firstWaitingType}</div>
                        <div class="queue-location">
                            <i class="fas fa-clock"></i> 
                            <span class="queue-status-badge waiting">MENUNGGU PANGGILAN</span>
                            ${totalWaiting > 1 ? '<span style="font-size:1.2vmin; color: #777d75; margin-left:8px;">(+' + (totalWaiting - 1) + ' antrian)</span>' : ''}
                        </div>
                    `;
                } else {
                    queueSection.classList.add('empty');
                    
                    container.innerHTML = `
                        <div class="queue-detail">Status Antrian</div>
                        <div class="queue-number empty">-</div>
                        <div class="patient-name">Tidak Ada Antrian</div>
                        <div class="queue-location">
                            <i class="fas fa-check-circle"></i> 
                            <span class="queue-status-badge empty">KOSONG</span>
                        </div>
                    `;
                }
            }

            previousCallingState = currentCallingState;
        }

        function updateQueueGrid(queueData) {
            var container = document.getElementById('queueGrid');
            var html = '';

            for (var i = 0; i < sortedTypes.length; i++) {
                var type = sortedTypes[i];
                var data = queueData[type];
                var config = typeConfig[type];
                
                if (data && config) {
                    var numberDisplay = '-';
                    var statusDisplay = 'Tidak Ada';
                    var statusIcon = 'fa-clock';
                    var remainingText = '';
                    var cardClass = '';
                    var statusColor = '';
                    
                    var isCalling = data.current ? true : false;
                    var hasWaiting = data.waiting_list && data.waiting_list.length > 0;
                    var hasLastCompleted = data.last_completed ? true : false;
                    
                    if (isCalling) {
                        numberDisplay = data.prefix + data.current;
                        statusDisplay = 'Dipanggil';
                        statusIcon = 'fa-bullhorn';
                        statusColor = '#123f68';
                        cardClass = 'calling-card';
                    } else if (hasWaiting) {
                        var firstNumber = data.waiting_list[0];
                        numberDisplay = data.prefix + firstNumber;
                        statusDisplay = 'Menunggu';
                        statusIcon = 'fa-clock';
                        statusColor = '#00a859';
                        
                        if (data.waiting_list.length > 1) {
                            remainingText = '(+' + (data.waiting_list.length - 1) + ')';
                        }
                    } else if (hasLastCompleted) {
                        numberDisplay = data.prefix + data.last_completed;
                        statusDisplay = 'Selesai';
                        statusIcon = 'fa-check-circle';
                        statusColor = '#64776b';
                        cardClass = 'completed-card';
                    } else {
                        numberDisplay = '-';
                        statusDisplay = 'Kosong';
                        statusIcon = 'fa-check-circle';
                        statusColor = '#68777d';
                    }
                    
                    html += `
                        <div class="queue-card ${cardClass}">
                            <div class="queue-card-header"><i class="${config.icon}"></i> ${type.replace('Loket ', '')}</div>
                            <div class="queue-card-body">
                                <div class="queue-ticket">${numberDisplay}</div>
                                <div class="queue-status"><i class="fas ${statusIcon}" style="color: ${statusColor};"></i> ${statusDisplay} ${remainingText}</div>
                            </div>
                        </div>
                    `;
                }
            }

            container.innerHTML = html;
        }

        async function updateDisplay() {
            var queueData = await fetchQueueData();
            if (!queueData) {
                console.log('Retry fetching data...');
                return;
            }
            
            updateCurrentQueueDisplay(queueData);
            updateQueueGrid(queueData);
        }

        function init() {
            updateDateTime();
            setInterval(updateDateTime, 1000);
            document.addEventListener('pointerdown', unlockSound);
            document.addEventListener('keydown', unlockSound);
            
            updateDisplay();
            setInterval(updateDisplay, POLL_INTERVAL);
            
            document.getElementById('loadingOverlay').classList.remove('active');
            
            if ('speechSynthesis' in window) {
                window.speechSynthesis.getVoices();
                window.speechSynthesis.addEventListener('voiceschanged', function() {
                    speechSynthesisReady = true;
                });
                setTimeout(function() {
                    speechSynthesisReady = true;
                }, 2000);
            }
        }

        document.addEventListener('visibilitychange', function() {
            if (!document.hidden) {
                updateDisplay();
            }
        });

        window.addEventListener('DOMContentLoaded', init);
    </script>
</body>
</html>
