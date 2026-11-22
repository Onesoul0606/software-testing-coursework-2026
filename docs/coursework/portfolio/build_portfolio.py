"""Build the portfolio PDF from portfolio_text.json.

Canonical source: docs/coursework/portfolio/portfolio_text.json
Canonical output: docs/coursework/Software_Testing.pdf

Usage (from the repository root):
    python -m pip install reportlab
    python docs/coursework/portfolio/build_portfolio.py

The layout follows the course template: three pages at most, 11pt body text,
one-inch margins, black body text and the template's blue headings.
Calibri is read from --font-dir (default: the Windows font folder).
"""
import argparse
import html
import json
import re
from pathlib import Path

from reportlab.lib.pagesizes import letter
from reportlab.lib.styles import ParagraphStyle
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import BaseDocTemplate, Frame, PageBreak, PageTemplate, Paragraph

HERE = Path(__file__).resolve().parent
TEMPLATE_BLUE = '#2F5496'   # heading colour used by the course portfolio template
LINK_COLOUR = '#164D70'
MAX_PAGES = 3
BODY_POINTS = 11


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument('--source', type=Path, default=HERE / 'portfolio_text.json')
    parser.add_argument('--output', type=Path, default=HERE.parent / 'Software_Testing.pdf')
    parser.add_argument('--font-dir', type=Path, default=Path(r'C:\Windows\Fonts'))
    args = parser.parse_args()
    data = json.loads(args.source.read_text(encoding='utf8'))
    links = data['links']
    pattern = re.compile('|'.join(re.escape(k) for k in sorted(links, key=len, reverse=True)))

    def markup(text):
        parts, start = [], 0
        for match in pattern.finditer(text):
            parts.append(html.escape(text[start:match.start()]))
            label = match.group()
            parts.append('<a href="' + html.escape(links[label], quote=True) + '" color="' + LINK_COLOUR + '">'
                         + html.escape(label) + '</a>')
            start = match.end()
        parts.append(html.escape(text[start:]))
        return ''.join(parts)

    pdfmetrics.registerFont(TTFont('PortfolioBody', str(args.font_dir / 'calibri.ttf')))
    pdfmetrics.registerFont(TTFont('PortfolioBold', str(args.font_dir / 'calibrib.ttf')))
    pdfmetrics.registerFontFamily('PortfolioBody', normal='PortfolioBody', bold='PortfolioBold')
    body = ParagraphStyle('body', fontName='PortfolioBody', fontSize=BODY_POINTS, leading=12.65,
                          spaceAfter=0, allowWidows=0, allowOrphans=0)
    question = ParagraphStyle('question', fontName='PortfolioBold', fontSize=BODY_POINTS, leading=12.65,
                              spaceBefore=3, spaceAfter=2, keepWithNext=True, textColor=TEMPLATE_BLUE)
    section = ParagraphStyle('section', fontName='PortfolioBold', fontSize=BODY_POINTS, leading=12.65,
                             spaceBefore=6, spaceAfter=3, keepWithNext=True, textColor=TEMPLATE_BLUE)
    sub = ParagraphStyle('sub', fontName='PortfolioBold', fontSize=11.5, leading=13.5, spaceAfter=4,
                         keepWithNext=True, textColor=TEMPLATE_BLUE)
    title = ParagraphStyle('title', fontName='PortfolioBold', fontSize=15, leading=18, spaceAfter=8,
                           keepWithNext=True)

    pages = []
    doc = BaseDocTemplate(str(args.output), pagesize=letter, leftMargin=72, rightMargin=72, topMargin=72,
                          bottomMargin=72, title=data['title'], author='')
    doc.addPageTemplates(PageTemplate(
        id='portfolio', onPage=lambda canvas, _doc: pages.append(canvas.getPageNumber()),
        frames=[Frame(72, 72, 468, 648, leftPadding=0, rightPadding=0, topPadding=0, bottomPadding=0)]))
    story = [Paragraph(html.escape(data['title']), title),
             Paragraph(html.escape(data['outline_heading']), sub),
             Paragraph(markup(data['outline']), body),
             Paragraph(html.escape(data['outcomes_heading']), section)]
    for key, heading in data['heads'].items():
        if key in data.get('page_break_before', []):
            story.append(PageBreak())
        if key.endswith('.1'):
            story.append(Paragraph(html.escape(data['sections'][key[0]]), section))
        story.append(Paragraph(html.escape(heading), question))
        story.append(Paragraph(markup(data['bodies'][key]), body))
    doc.build(story)
    count = max(pages)
    words = len(data['outline'].split()) + sum(len(v.split()) for v in data['bodies'].values())
    print(json.dumps({'output': str(args.output), 'pages': count, 'body_points': BODY_POINTS, 'body_words': words}))
    if count > MAX_PAGES:
        raise SystemExit(f'{count} pages: the portfolio limit is {MAX_PAGES}')


if __name__ == '__main__':
    main()
