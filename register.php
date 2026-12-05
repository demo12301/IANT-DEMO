<?php
// Run with: php -S 0.0.0.0:8000
if ($_SERVER["REQUEST_METHOD"] === "POST") {
    $name = htmlspecialchars(trim($_POST["student_name"] ?? "Student"));
    $courseRaw = $_POST["course"] ?? "Web Development|10000";
    $parts = explode("|", $courseRaw);
    $courseName = htmlspecialchars($parts[0]);
    $baseFee = isset($parts[1]) ? (float)$parts[1] : 10000;
    $marks = (int)($_POST["marks"] ?? 0);

    // Server-side business logic
    $discount = ($marks >= 80) ? ($baseFee * 0.20) : 0;
    $finalFee = $baseFee - $discount;

    error_log("[PHP SERVER] Processed: $name | Course: $courseName | Marks: $marks% | Payable: Rs. $finalFee");

    echo "<!DOCTYPE html><html><head><meta charset='UTF-8'><title>PHP Receipt</title></head>";
    echo "<body style='font-family:Arial,sans-serif;background:#f5f3ff;padding:30px;'>";
    echo "<div style='max-width:480px;margin:auto;background:#fff;padding:24px;border-radius:10px;border-top:5px solid #7c3aed;box-shadow:0 4px 12px rgba(0,0,0,0.08);'>";
    echo "<span style='background:#ede9fe;color:#5b21b6;padding:4px 8px;border-radius:4px;font-size:12px;font-weight:bold;'>PROCESSED BY PHP SERVER</span>";
    echo "<h2 style='margin-top:12px;color:#1e1b4b;'>Admission Fee Receipt</h2>";
    echo "<p><strong>Student Name:</strong> $name</p>";
    echo "<p><strong>Course Track:</strong> $courseName</p>";
    echo "<p><strong>Base Course Fee:</strong> Rs. " . number_format($baseFee, 2) . "</p>";
    echo "<p><strong>Exam Marks:</strong> $marks% (" . ($marks >= 80 ? "20% Merit Scholarship Applied" : "Standard Fee") . ")</p>";
    echo "<p><strong>Discount Saved:</strong> Rs. " . number_format($discount, 2) . "</p>";
    echo "<hr><h3 style='color:#5b21b6;'>Net Payable Fee: Rs. " . number_format($finalFee, 2) . "</h3>";
    echo "<a href='http://localhost:8000/index.html' style='display:inline-block;margin-top:12px;color:#5b21b6;font-weight:bold;'>&larr; Back to Portal</a>";
    echo "</div></body></html>";
} else {
    header("Location: index.html");
    exit;
}
?>
