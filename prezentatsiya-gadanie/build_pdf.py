#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""PDF-версия презентации «Гадание» — 12 слайдов, 16:9, тёмная мистика."""
import os
from reportlab.lib.pagesizes import landscape
from reportlab.lib.units import inch
from reportlab.lib.colors import HexColor
from reportlab.pdfgen import canvas
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.lib.utils import ImageReader

BASE = os.path.dirname(os.path.abspath(__file__))
IMG = os.path.join(BASE, "img")
OUT = os.path.join(BASE, "Gadanie.pdf")

# шрифты с кириллицей
pdfmetrics.registerFont(TTFont("DejaVu", "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"))
pdfmetrics.registerFont(TTFont("DejaVu-Bold", "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"))
pdfmetrics.registerFont(TTFont("DejaVuSerif", "/usr/share/fonts/truetype/dejavu/DejaVuSerif.ttf"))
pdfmetrics.registerFont(TTFont("DejaVuSerif-Bold", "/usr/share/fonts/truetype/dejavu/DejaVuSerif-Bold.ttf"))

W, H = 13.33 * inch, 7.5 * inch  # 16:9

BG = HexColor("#1A0F2E")
BG2 = HexColor("#2D1B4E")
CARD = HexColor("#2A1E4A")
GOLD = HexColor("#D4AF37")
GOLD_L = HexColor("#E8C874")
CREAM = HexColor("#F5EFE0")
MUTED = HexColor("#C9B8E8")

c = canvas.Canvas(OUT, pagesize=(W, H))
c.setTitle("Гадание — презентация")
c.setAuthor("Презентация по гаданию")

def bg():
    c.setFillColor(BG)
    c.rect(0, 0, W, H, stroke=0, fill=1)

def header(num, kicker, title, subtitle=None):
    # золотая линия
    c.setFillColor(GOLD)
    c.rect(0.6*inch, H-0.55*inch, 0.9*inch, 0.06*inch, stroke=0, fill=1)
    c.setFillColor(GOLD_L)
    c.setFont("DejaVu-Bold", 11)
    c.drawString(0.6*inch, H-0.85*inch, kicker.upper())
    c.setFillColor(CREAM)
    c.setFont("DejaVuSerif-Bold", 30)
    c.drawString(0.6*inch, H-1.35*inch, title)
    if subtitle:
        c.setFillColor(MUTED)
        c.setFont("DejaVu", 13)
        # курсив недоступен в DejaVuSans обычном — используем обычный
        c.drawString(0.6*inch, H-1.7*inch, subtitle)
    c.setFillColor(GOLD)
    c.setFont("DejaVuSerif-Bold", 22)
    c.drawRightString(W-0.6*inch, H-0.75*inch, f"{num:02d}")
    c.setFillColor(MUTED)
    c.setFont("DejaVu", 10)
    c.drawRightString(W-0.6*inch, H-1.05*inch, "гадание")

def footer():
    c.setFillColor(MUTED)
    c.setFont("DejaVu", 9)
    c.drawString(0.6*inch, 0.35*inch, "Гадание • язык символов •")
    c.setFillColor(GOLD)
    c.drawRightString(W-0.6*inch, 0.35*inch, "✦ ✦ ✦")

def draw_image(name, x, y_top, w, h):
    """x,y_top — левый верхний угол в дюймах от верха страницы"""
    path = os.path.join(IMG, name)
    if not os.path.exists(path):
        return
    # золотая рамка
    c.setFillColor(GOLD)
    c.roundRect((x-0.06)*inch, H-(y_top+h+0.06)*inch, (w+0.12)*inch, (h+0.12)*inch, 8, stroke=0, fill=1)
    try:
        img = ImageReader(path)
        c.drawImage(img, x*inch, H-(y_top+h)*inch, width=w*inch, height=h*inch, preserveAspectRatio=True, anchor='c', mask='auto')
    except Exception as e:
        print("img fail", name, e)

def bullets(x, y_top, w, items, size=13, leading=19):
    """items: список (bold, rest)"""
    y = H - y_top*inch
    for bold_part, rest in items:
        c.setFillColor(GOLD_L)
        c.setFont("DejaVu-Bold", size)
        c.drawString(x*inch, y, "✦")
        # bold часть
        c.setFont("DejaVu-Bold", size)
        bw = c.stringWidth(bold_part, "DejaVu-Bold", size)
        c.setFillColor(GOLD_L)
        c.drawString((x+0.28)*inch, y, bold_part)
        # остаток — перенос по словам
        c.setFillColor(CREAM)
        c.setFont("DejaVu", size)
        text = rest
        max_w = w*inch - 0.28*inch - bw
        # если bold длинный, переносим остаток на следующую строку
        words = text.split()
        line = ""
        first_line = True
        cur_x = (x+0.28)*inch + bw
        cur_max = max_w
        for word in words:
            test = (line + " " + word).strip()
            if c.stringWidth(test, "DejaVu", size) <= cur_max:
                line = test
            else:
                c.drawString(cur_x, y, line)
                y -= leading
                cur_x = (x+0.28)*inch
                cur_max = w*inch - 0.28*inch
                line = word
        if line:
            c.drawString(cur_x, y, line)
        y -= leading + 8
    return y

def card(x, y_top, w, h, title, body, tsize=14, bsize=11):
    y = H - (y_top+h)*inch
    c.setFillColor(CARD)
    c.setStrokeColor(GOLD)
    c.setLineWidth(0.75)
    c.roundRect(x*inch, y, w*inch, h*inch, 10, stroke=1, fill=1)
    c.setFillColor(GOLD_L)
    c.setFont("DejaVuSerif-Bold", tsize)
    c.drawString((x+0.25)*inch, H-(y_top+0.45)*inch, title)
    c.setFillColor(CREAM)
    c.setFont("DejaVu", bsize)
    # многострочный текст с переносом
    ty = H-(y_top+0.85)*inch
    max_w = (w-0.5)*inch
    for para in body.split("\n"):
        if para.strip() == "":
            ty -= 8
            continue
        words = para.split()
        line = ""
        for word in words:
            test = (line + " " + word).strip()
            if c.stringWidth(test, "DejaVu", bsize) <= max_w:
                line = test
            else:
                c.drawString((x+0.25)*inch, ty, line)
                ty -= 15
                line = word
        if line:
            c.drawString((x+0.25)*inch, ty, line)
            ty -= 15

def quote_bar(x, y_top, w, h, text, size=13):
    y = H - (y_top+h)*inch
    c.setFillColor(BG2)
    c.setStrokeColor(GOLD)
    c.setLineWidth(0.75)
    c.roundRect(x*inch, y, w*inch, h*inch, 8, stroke=1, fill=1)
    c.setFillColor(GOLD_L)
    c.setFont("DejaVuSerif-Bold", size)
    # центрируем, перенос если длинная
    max_w = (w-0.6)*inch
    if c.stringWidth(text, "DejaVuSerif-Bold", size) <= max_w:
        tw = c.stringWidth(text, "DejaVuSerif-Bold", size)
        c.drawString(x*inch + (w*inch - tw)/2, y + h*inch/2 - size/3, text)
    else:
        c.setFont("DejaVu", 12)
        c.setFillColor(CREAM)
        words = text.split()
        line = ""
        ty = y + h*inch - 0.3*inch
        for word in words:
            test = (line + " " + word).strip()
            if c.stringWidth(test, "DejaVu", 12) <= max_w:
                line = test
            else:
                tw = c.stringWidth(line, "DejaVu", 12)
                c.drawString(x*inch + (w*inch - tw)/2, ty, line)
                ty -= 16
                line = word
        if line:
            tw = c.stringWidth(line, "DejaVu", 12)
            c.drawString(x*inch + (w*inch - tw)/2, ty, line)

def new_slide():
    c.showPage()
    bg()

# ---------- СЛАЙД 1 ----------
bg()
header(1, "начнём с главного", "Что такое гадание?", "Не магия из кино, а язык символов, на котором мы разговариваем с собой")
draw_image("hero.jpg", 7.6, 0.6, 5.1, 2.9)
bullets(0.6, 2.4, 6.6, [
    ("Гадание — ", "практика поиска ответа через символы: карты, руны, звёзды, сны, числа."),
    ("Это не наука. ", "Гадание не предскажет точную дату и не заменит врача или юриста. Оно помогает увидеть ситуацию под другим углом."),
    ("Зачем гадают? ", "Понять себя, принять решение, получить поддержку в неопределённости, просто — ради атмосферы и интереса."),
], size=13)
quote_bar(0.6, 5.9, 12.13, 0.85, "Главный вопрос гадания — не «что будет?», а «что я чувствую и чего хочу на самом деле?»", size=14)
footer()

# ---------- СЛАЙД 2 ----------
new_slide()
header(2, "история", "5000 лет вопросов к будущему", "Гадание было в каждой культуре — менялись только инструменты")
items = [
    ("Древний Египет", "Толкование снов, жрецы, храмы. Сны считали посланиями богов."),
    ("Китай", "И-Цзин — «Книга Перемен». 64 гексаграммы, гадание на монетах Инь–Ян."),
    ("Скандинавия", "Руны — письменность германцев с I–II века н. э. Позже стали символами судьбы."),
    ("Европа, XV век", "Таро сначала — карточная игра. Эзотерическое толкование появилось в XVIII–XIX веках."),
    ("Сегодня", "TikTok, Telegram-боты, приложения. Гадание стало частью поп-культуры и самопознания."),
]
x = 0.6
for t, b in items:
    card(x, 2.5, 2.32, 3.1, t, b, tsize=13, bsize=11)
    x += 2.5
quote_bar(0.6, 5.95, 12.13, 0.8, "Единой «древней традиции Таро» не существует: современное гадание собрано из разных эпох и школ.", size=12)
footer()

# ---------- СЛАЙД 3 ----------
new_slide()
header(3, "инструмент №1", "Таро: 78 карт — один сюжет", "Карты не предсказывают, они рассказывают историю")
draw_image("tarot.jpg", 0.6, 2.3, 5.2, 3.0)
bullets(6.2, 2.3, 6.5, [
    ("22 Старших аркана — ", "крупные темы: Шут, Маг, Луна, Звезда, Солнце. Путь героя и большие перемены."),
    ("56 Младших аркана — ", "повседневность: чувства, дела, мысли, обстоятельства. Масти: Жезлы, Кубки, Мечи, Пентакли."),
    ("Как читают: ", "вопрос → карты → позиции расклада → связи между картами. Значение рождается из сочетания, а не из одной карты."),
], size=13)
quote_bar(6.2, 5.5, 6.5, 0.7, "Совет: сначала сформулируй вопрос, потом тяни карты.", size=12)
footer()

# ---------- СЛАЙД 4 ----------
new_slide()
header(4, "инструмент №2", "Руны: 24 знака севера", "Письменность, которая стала языком судьбы")
draw_image("runes.jpg", 7.6, 0.6, 5.1, 2.9)
bullets(0.6, 2.4, 6.6, [
    ("Старший Футарк — ", "24 руны, три группы (атта) по восемь. Самая древняя система, ~150–800 годы."),
    ("Примеры: ", "Феху — богатство, Уруз — сила, Ансуз — знание, Райдо — путь, Гебо — дар и партнёрство."),
    ("Расклады: ", "одна руна — быстрый совет; три руны — прошлое / настоящее / будущее; Кельтский крест — глубокий разбор."),
], size=13)
quote_bar(0.6, 5.9, 12.13, 0.85, "Руны вытягивают из мешочка или бросают на ткань — случайность считается знаком.", size=13)
footer()

# ---------- СЛАЙД 5 ----------
new_slide()
header(5, "инструмент №3", "Астрология и нумерология", "Когда ответ ищут в звёздах и числах")
draw_image("astro.jpg", 0.6, 2.3, 5.2, 3.0)
card(6.2, 2.3, 3.15, 2.0, "Астрология", "Планеты, знаки зодиака, натальная карта по дате и времени рождения. Вопросы: характер, совместимость, периоды жизни.", bsize=11)
card(9.55, 2.3, 3.15, 2.0, "Нумерология", "Числа даты рождения: число жизненного пути, судьбы, имени. Вопросы: предназначение, сильные стороны, циклы.", bsize=11)
bullets(6.2, 4.6, 6.5, [
    ("Гороскоп в газете — ", "упрощение. Серьёзная астрология строится на точной карте неба."),
    ("Нумерология — ", "игра с числами: сложение цифр даты даёт «твой» код."),
], size=12)
footer()

# ---------- СЛАЙД 6 ----------
new_slide()
header(6, "инструмент №4", "Народные гадания", "То, что делали бабушки — и что до сих пор делают")
draw_image("folk.jpg", 7.6, 0.6, 5.1, 2.9)
cards = [
    ("Кофейная гуща", "Пьют кофе, переворачивают чашку, читают фигуры на дне. Свободные ассоциации."),
    ("Воск и вода", "Льют растопленный воск в воду, смотрят на застывшую форму — что напоминает?"),
    ("Сны и зеркало", "Сонник, гадание в зеркале в полночь, на суженого, на святки."),
    ("И-Цзин и Ифа", "Китай: монеты и 64 гексаграммы. Африка: Ифа на раковинах каури — жреческая традиция."),
]
x = 0.6
for t, b in cards:
    card(x, 2.5, 2.95, 2.2, t, b, tsize=13, bsize=11)
    x += 3.1
c.setFillColor(MUTED)
c.setFont("DejaVu", 12)
c.drawCentredString(W/2, H-5.45*inch, "Общее у всех народных способов: нет жёсткого «правильного» ответа — важна твоя реакция и ассоциация.")
footer()

# ---------- СЛАЙД 7 ----------
new_slide()
header(7, "практика", "Как проходит гадание: 5 шагов", "От вопроса до толкования — без суеты")
draw_image("ritual.jpg", 0.6, 2.3, 5.2, 3.0)
bullets(6.2, 2.3, 6.5, [
    ("1. Вопрос. ", "Чётко и конкретно: «Что мне важно учесть при выборе?» вместо «Что будет?»."),
    ("2. Настройка. ", "Пауза, дыхание, тишина. Без спешки — иначе ответ будет шумом."),
    ("3. Инструмент. ", "Карты, руны, кости, монеты — что ближе именно тебе."),
    ("4. Расклад. ", "Вытягиваешь / бросаешь / раскладываешь по позициям."),
    ("5. Толкование. ", "Сначала — что чувствуешь ты, потом — что говорит традиция."),
], size=13)
footer()

# ---------- СЛАЙД 8 ----------
new_slide()
header(8, "практика", "Популярные расклады", "От быстрого ответа до глубокого разбора")
card(0.6, 2.4, 3.9, 3.4, "Одна карта / руна", "Быстрый ответ на конкретный вопрос.\n\n• Что сейчас главное?\n• На что обратить внимание?\n• Совет на день", bsize=12)
card(4.7, 2.4, 3.9, 3.4, "Три карты / руны", "Классика жанра.\n\n• Прошлое — корень ситуации\n• Настоящее — что происходит\n• Будущее — куда ведёт курс", bsize=12)
card(8.8, 2.4, 3.9, 3.4, "Кельтский крест", "10 позиций, самый подробный.\n\n• Ситуация, вызов, основа, прошлое, цель, будущее, ты, окружение, надежды и страхи, итог", bsize=12)
c.setFillColor(GOLD_L)
c.setFont("DejaVu", 13)
c.drawCentredString(W/2, H-6.25*inch, "Чем сложнее расклад — тем важнее вопрос. Не делай «Кельтский крест» ради шутки.")
footer()

# ---------- СЛАЙД 9 ----------
new_slide()
header(9, "почему мы верим", "Психология гадания", "Три эффекта, которые работают на нас")
card(0.6, 2.4, 3.9, 3.6, "Эффект Барнума", "1948–49, психолог Бертрам Форер: всем студентам раздали одинаковый «личный» гороскоп. Средняя оценка точности — 4,3 из 5.\n\nОбщие фразы кажутся очень личными.", bsize=11)
card(4.7, 2.4, 3.9, 3.6, "Подтверждение", "Сбывшееся запоминаем, несбывшееся — забываем.\n\n«Мне же предсказали!» — работает только на совпадениях. Статистику никто не ведёт.", bsize=11)
card(8.8, 2.4, 3.9, 3.6, "Иллюзия контроля", "В неопределённости хочется опоры.\n\nГадание даёт ощущение: «я предупреждён — значит, вооружён». Даже если это просто пауза и поддержка.", bsize=11)
footer()

# ---------- СЛАЙД 10 ----------
new_slide()
header(10, "сегодня", "Гадание в 2026 году", "От салонов Ленорман — до Telegram-ботов")
bullets(0.6, 2.4, 6.6, [
    ("Соцсети и боты. ", "Ежедневные карты дня, руны в сторис, астроподкасты. Гадание стало привычкой, как погода."),
    ("Самопознание. ", "Многие используют Таро как дневник и инструмент рефлексии, а не как «предсказание»."),
    ("Эстетика. ", "Dark academia, witchy-стиль, свечи и кристаллы — гадание как атмосфера и творчество."),
], size=13)
draw_image("hero.jpg", 7.6, 2.4, 5.1, 2.9)
quote_bar(0.6, 5.9, 12.13, 0.85, "Главный сдвиг: от «скажи, что будет» — к «помоги мне понять, что я хочу».", size=14)
footer()

# ---------- СЛАЙД 11 ----------
new_slide()
header(11, "честно", "Польза и границы", "Что гадание может — и чего не может")
card(0.6, 2.4, 5.9, 3.6, "✓  Польза", "• Пауза перед решением\n• Разговор о чувствах через символы\n• Новая точка зрения на ситуацию\n• Творчество и игра воображения\n• Поддержка в трудный момент", bsize=12)
card(6.8, 2.4, 5.9, 3.6, "✕  Границы", "• Не заменяет врача, юриста, финансиста\n• Не даёт точную дату и гарантию\n• Не решает за другого человека\n• Не отменяет факты и ответственность\n\nПравило: гадание — для размышления, решение — за тобой.", bsize=12)
footer()

# ---------- СЛАЙД 12 ----------
new_slide()
header(12, "итог", "Гадание — это зеркало", "Символы не знают будущего. Они помогают задать себе честные вопросы.")
bullets(0.6, 2.5, 7.2, [
    ("Таро, руны, звёзды ", "и народные способы — разные языки для одного: понять себя."),
    ("Сила гадания — ", "не в «предсказании», а в паузе, ассоциации и разговоре с собой."),
    ("Относись к нему ", "как к игре и рефлексии — и оно будет работать на тебя."),
], size=13)
quote_bar(0.6, 5.3, 7.2, 1.0, "Вопрос залу: а ты когда-нибудь гадал(а)? Что выпало — и что ты в этом услышал(а)?", size=12)
draw_image("tarot.jpg", 8.2, 2.5, 4.5, 2.6)
c.setFillColor(MUTED)
c.setFont("DejaVu", 8)
c.drawString(0.6*inch, 0.65*inch, "Источники: Википедия «Эффект Барнума»; Lifehacker «Почему умные люди верят в гороскопы»; Ethnomir «Способы гаданий»; SajuWiki «Гадание на рунах». Картинки нарисованы специально для этой презентации.")
footer()

c.save()
print(f"Saved: {OUT}")
