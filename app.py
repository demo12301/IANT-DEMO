# Run with: python3 app.py (Uses built-in Python standard library - zero pip install needed!)
from http.server import HTTPServer, BaseHTTPRequestHandler
from urllib.parse import parse_qs
import html

class SmartCampusHandler(BaseHTTPRequestHandler):
    def do_GET(self):
        if self.path in ("/", "/index.html"):
            with open("index.html", "rb") as f:
                content = f.read()
            self.send_response(200)
            self.send_header("Content-Type", "text/html; charset=utf-8")
            self.end_headers()
            self.wfile.write(content)
        else:
            self.send_response(404)
            self.end_headers()

    def do_POST(self):
        if self.path == "/register":
            length = int(self.headers.get("Content-Length", 0))
            raw_data = self.rfile.read(length).decode("utf-8")
            form = parse_qs(raw_data)

            name = html.escape(form.get("student_name", ["Student"])[0].strip())
            course_raw = form.get("course", ["Python Full Stack|12000"])[0]
            course_name, fee_str = course_raw.split("|")
            course_name = html.escape(course_name)
            base_fee = float(fee_str)
            marks = int(form.get("marks", ["0"])[0])

            # Server-side business logic
            discount = base_fee * 0.20 if marks >= 80 else 0.0
            final_fee = base_fee - discount
            status_text = "20% Merit Scholarship Applied" if marks >= 80 else "Standard Fee"

            print(f"[PYTHON SERVER] Processed: {name} | Course: {course_name} | Marks: {marks}% | Payable: Rs. {final_fee:.2f}")

            response_html = f"""<!DOCTYPE html>
<html><head><meta charset='UTF-8'><title>Python Receipt</title></head>
<body style='font-family:Arial,sans-serif;background:#eff6ff;padding:30px;'>
  <div style='max-width:480px;margin:auto;background:#fff;padding:24px;border-radius:10px;border-top:5px solid #2563eb;box-shadow:0 4px 12px rgba(0,0,0,0.08);'>
    <span style='background:#dbeafe;color:#1e40af;padding:4px 8px;border-radius:4px;font-size:12px;font-weight:bold;'>PROCESSED BY PYTHON HTTP SERVER</span>
    <h2 style='margin-top:12px;color:#1e3a8a;'>Admission Fee Receipt</h2>
    <p><strong>Student Name:</strong> {name}</p>
    <p><strong>Course Track:</strong> {course_name}</p>
    <p><strong>Base Course Fee:</strong> Rs. {base_fee:,.2f}</p>
    <p><strong>Exam Marks:</strong> {marks}% ({status_text})</p>
    <p><strong>Discount Saved:</strong> Rs. {discount:,.2f}</p>
    <hr><h3 style='color:#1d4ed8;'>Net Payable Fee: Rs. {final_fee:,.2f}</h3>
    <a href='http://localhost:5000/index.html' style='display:inline-block;margin-top:12px;color:#1d4ed8;font-weight:bold;'>&larr; Back to Portal</a>
  </div>
</body></html>"""
            self.send_response(200)
            self.send_header("Content-Type", "text/html; charset=utf-8")
            self.end_headers()
            self.wfile.write(response_html.encode("utf-8"))

if __name__ == "__main__":
    server = HTTPServer(("0.0.0.0", 5000), SmartCampusHandler)
    print("Python Server running at http://localhost:5000")
    server.serve_forever()
