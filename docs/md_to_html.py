import markdown
from pathlib import Path

md_path = Path(__file__).parent / "JetSnack-Repo-Deep-Notes.md"
html_path = Path(__file__).parent / "JetSnack-Repo-Deep-Notes.html"

md = md_path.read_text(encoding="utf-8")
body = markdown.markdown(md, extensions=["tables", "fenced_code", "toc"])

css = """
@page { size: A4; margin: 12mm 14mm; }
body { font-family: Segoe UI, Calibri, Arial, sans-serif; font-size: 9pt; line-height: 1.35; color: #1a1a1a; }
h1 { font-size: 16pt; color: #0d47a1; border-bottom: 2px solid #0d47a1; padding-bottom: 4px; margin-top: 0; }
h2 { font-size: 11pt; color: #1565c0; border-bottom: 1px solid #ccc; margin-top: 16px; page-break-after: avoid; }
h3 { font-size: 10pt; color: #333; margin-top: 10px; page-break-after: avoid; }
blockquote { background: #fff8e1; border-left: 4px solid #ffc107; margin: 8px 0; padding: 6px 10px; font-size: 8.5pt; }
code { font-family: Consolas, monospace; font-size: 8pt; background: #f5f5f5; padding: 1px 3px; }
pre { background: #f5f5f5; border: 1px solid #ddd; padding: 8px; font-size: 7.5pt; white-space: pre-wrap; }
table { border-collapse: collapse; width: 100%; font-size: 8pt; margin: 6px 0 10px 0; page-break-inside: avoid; }
th, td { border: 1px solid #bbb; padding: 3px 6px; text-align: left; vertical-align: top; }
th { background: #e3f2fd; }
ul, ol { margin: 4px 0 8px 18px; }
li { margin-bottom: 2px; }
hr { border: none; border-top: 1px solid #ddd; margin: 12px 0; }
strong { color: #0d47a1; }
"""

html = f"""<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <title>JetSnack Deep Notes</title>
  <style>{css}</style>
</head>
<body>
{body}
</body>
</html>
"""

html_path.write_text(html, encoding="utf-8")
print(f"Wrote {html_path} ({html_path.stat().st_size} bytes)")
