#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Презентация «Гадание» — тёмная мистика, золото, луна. Без титульника и ГОСТ."""
from pptx import Presentation
from pptx.util import Inches, Pt, Emu
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE
import os

BASE = os.path.dirname(os.path.abspath(__file__))
IMG = os.path.join(BASE, "img")
OUT = os.path.join(BASE, "Gadanie.pptx")

# --- палитра ---
BG = RGBColor(0x1A, 0x0F, 0x2E)       # глубокий фиолет
BG2 = RGBColor(0x2D, 0x1B, 0x4E)      # фиолет
CARD = RGBColor(0x2A, 0x1E, 0x4A)     # карточка
GOLD = RGBColor(0xD4, 0xAF, 0x37)     # золото
GOLD_L = RGBColor(0xE8, 0xC8, 0x74)   # светлое золото
CREAM = RGBColor(0xF5, 0xEF, 0xE0)    # кремовый текст
MUTED = RGBColor(0xC9, 0xB8, 0xE8)    # приглушённый лавандовый
WHITE = RGBColor(0xFF, 0xFF, 0xFF)

prs = Presentation()
prs.slide_width = Inches(13.33)
prs.slide_height = Inches(7.5)
prs.core_properties.title = "Гадание"
prs.core_properties.subject = "Презентация по гаданию"

BLANK = prs.slide_layouts[6]  # пустой макет

def set_bg(slide, color=BG):
    fill = slide.background.fill
    fill.solid()
    fill.fore_color.rgb = color

def add_shape(slide, left, top, width, height, fill_color=None, line_color=None, line_width=None, shape=MSO_SHAPE.ROUNDED_RECTANGLE):
    shp = slide.shapes.add_shape(shape, Inches(left), Inches(top), Inches(width), Inches(height))
    shp.line.fill.background()
    if fill_color:
        shp.fill.solid()
        shp.fill.fore_color.rgb = fill_color
    else:
        shp.fill.background()
    if line_color:
        shp.line.color.rgb = line_color
        shp.line.width = Pt(line_width or 1)
    else:
        shp.line.fill.background()
    return shp

def add_text(slide, left, top, width, height, text, size=14, bold=False, color=CREAM, align=PP_ALIGN.LEFT, font="Calibri", italic=False):
    txBox = slide.shapes.add_textbox(Inches(left), Inches(top), Inches(width), Inches(height))
    tf = txBox.text_frame
    tf.word_wrap = True
    p = tf.paragraphs[0]
    p.text = text
    p.font.size = Pt(size)
    p.font.bold = bold
    p.font.color.rgb = color
    p.font.name = font
    p.font.italic = italic
    p.alignment = align
    p.line_spacing = 1.15
    return txBox

def add_para(text_frame, text, size=13, bold=False, color=CREAM, align=PP_ALIGN.LEFT, font="Calibri", italic=False, space_after=Pt(6), space_before=Pt(0)):
    p = text_frame.add_paragraph()
    p.text = text
    p.font.size = Pt(size)
    p.font.bold = bold
    p.font.color.rgb = color
    p.font.name = font
    p.font.italic = italic
    p.alignment = align
    p.space_after = space_after
    p.space_before = space_before
    p.line_spacing = 1.2
    return p

def header(slide, num, kicker, title, subtitle=None):
    # верхняя золотая линия
    add_shape(slide, 0.6, 0.45, 0.9, 0.06, fill_color=GOLD, shape=MSO_SHAPE.RECTANGLE)
    add_text(slide, 0.6, 0.6, 6, 0.4, kicker.upper(), size=11, bold=True, color=GOLD_L, font="Calibri")
    add_text(slide, 0.6, 0.95, 8.5, 0.9, title, size=32, bold=True, color=CREAM, font="Georgia")
    if subtitle:
        add_text(slide, 0.6, 1.65, 8.5, 0.6, subtitle, size=14, color=MUTED, font="Calibri", italic=True)
    # номер слайда справа
    add_text(slide, 11.9, 0.5, 0.8, 0.5, f"{num:02d}", size=22, bold=True, color=GOLD, align=PP_ALIGN.RIGHT, font="Georgia")
    add_text(slide, 11.2, 0.95, 1.5, 0.4, "гадание", size=10, color=MUTED, align=PP_ALIGN.RIGHT, font="Calibri")

def footer(slide, text="Гадание • язык символов •"):
    add_text(slide, 0.6, 7.05, 8, 0.3, text, size=9, color=MUTED, font="Calibri")
    # звёздочки
    add_text(slide, 12.0, 7.05, 0.7, 0.3, "✦ ✦ ✦", size=10, color=GOLD, align=PP_ALIGN.RIGHT, font="Calibri")

def add_image(slide, img_name, left, top, width, height):
    path = os.path.join(IMG, img_name)
    if os.path.exists(path):
        # золотая рамка-подложка
        add_shape(slide, left-0.06, top-0.06, width+0.12, height+0.12, fill_color=GOLD, shape=MSO_SHAPE.ROUNDED_RECTANGLE)
        slide.shapes.add_picture(path, Inches(left), Inches(top), Inches(width), Inches(height))

def bullet_box(slide, left, top, width, height, items, size=13):
    """items: список (bold_part, rest) или строк"""
    txBox = slide.shapes.add_textbox(Inches(left), Inches(top), Inches(width), Inches(height))
    tf = txBox.text_frame
    tf.word_wrap = True
    first = True
    for it in items:
        if first:
            p = tf.paragraphs[0]
            first = False
        else:
            p = tf.add_paragraph()
        p.space_after = Pt(8)
        p.line_spacing = 1.25
        if isinstance(it, tuple):
            run_b = p.add_run()
            run_b.text = "✦  " + it[0]
            run_b.font.size = Pt(size)
            run_b.font.bold = True
            run_b.font.color.rgb = GOLD_L
            run_b.font.name = "Calibri"
            run = p.add_run()
            run.text = it[1]
            run.font.size = Pt(size)
            run.font.color.rgb = CREAM
            run.font.name = "Calibri"
        else:
            run = p.add_run()
            run.text = "✦  " + it
            run.font.size = Pt(size)
            run.font.color.rgb = CREAM
            run.font.name = "Calibri"
    return txBox

def card(slide, left, top, width, height, title, body, title_size=15, body_size=12):
    add_shape(slide, left, top, width, height, fill_color=CARD, line_color=GOLD, line_width=0.75)
    add_text(slide, left+0.25, top+0.2, width-0.5, 0.5, title, size=title_size, bold=True, color=GOLD_L, font="Georgia")
    add_text(slide, left+0.25, top+0.7, width-0.5, height-0.9, body, size=body_size, color=CREAM, font="Calibri")

# ============================================================
# СЛАЙД 1 — Что такое гадание (без титульника, сразу контент)
# ============================================================
s = prs.slides.add_slide(BLANK)
set_bg(s)
header(s, 1, "начнём с главного", "Что такое гадание?", "Не магия из кино, а язык символов, на котором мы разговариваем с собой")
add_image(s, "hero.jpg", 7.6, 0.6, 5.1, 2.9)
bullet_box(s, 0.6, 2.4, 6.6, 3.2, [
    ("Гадание — ", "практика поиска ответа через символы: карты, руны, звёзды, сны, числа."),
    ("Это не наука. ", "Гадание не предскажет точную дату и не заменит врача или юриста. Оно помогает увидеть ситуацию под другим углом."),
    ("Зачем гадают? ", "Понять себя, принять решение, получить поддержку в неопределённости, просто — ради атмосферы и интереса."),
], size=14)
# нижняя плашка
add_shape(s, 0.6, 5.9, 12.13, 0.85, fill_color=BG2, line_color=GOLD, line_width=0.75)
add_text(s, 0.9, 6.05, 11.5, 0.6, "Главный вопрос гадания — не «что будет?», а «что я чувствую и чего хочу на самом деле?»", size=15, bold=True, color=GOLD_L, align=PP_ALIGN.CENTER, font="Georgia")
footer(s)

# ============================================================
# СЛАЙД 2 — История
# ============================================================
s = prs.slides.add_slide(BLANK)
set_bg(s)
header(s, 2, "история", "5000 лет вопросов к будущему", "Гадание было в каждой культуре — менялись только инструменты")
# таймлайн: 5 карточек
items = [
    ("Древний Египет", "Толкование снов, жрецы, храмы. Сны считали посланиями богов."),
    ("Китай", "И-Цзин — «Книга Перемен». 64 гексаграммы, гадание на монетах Инь–Ян."),
    ("Скандинавия", "Руны — письменность германцев с I–II века н. э. Позже стали символами судьбы."),
    ("Европа, XV век", "Таро сначала — карточная игра. Эзотерическое толкование появилось в XVIII–XIX веках."),
    ("Сегодня", "TikTok, Telegram-боты, приложения. Гадание стало частью поп-культуры и самопознания."),
]
x = 0.6
for title, body in items:
    card(s, x, 2.5, 2.32, 3.1, title, body, title_size=14, body_size=11.5)
    x += 2.5
add_shape(s, 0.6, 5.95, 12.13, 0.8, fill_color=BG2, line_color=GOLD, line_width=0.75)
add_text(s, 0.9, 6.1, 11.5, 0.5, "Единой «древней традиции Таро» не существует: современное гадание собрано из разных эпох и школ.", size=13, color=CREAM, align=PP_ALIGN.CENTER, font="Calibri", italic=True)
footer(s)

# ============================================================
# СЛАЙД 3 — Таро
# ============================================================
s = prs.slides.add_slide(BLANK)
set_bg(s)
header(s, 3, "инструмент №1", "Таро: 78 карт — один сюжет", "Карты не предсказывают, они рассказывают историю")
add_image(s, "tarot.jpg", 0.6, 2.3, 5.2, 3.0)
bullet_box(s, 6.2, 2.3, 6.5, 3.0, [
    ("22 Старших аркана — ", "крупные темы: Шут, Маг, Луна, Звезда, Солнце. Путь героя и большие перемены."),
    ("56 Младших аркана — ", "повседневность: чувства, дела, мысли, обстоятельства. Масти: Жезлы, Кубки, Мечи, Пентакли."),
    ("Как читают: ", "вопрос → карты → позиции расклада → связи между картами. Значение рождается из сочетания, а не из одной карты."),
], size=13.5)
add_shape(s, 6.2, 5.5, 6.5, 0.7, fill_color=BG2, line_color=GOLD, line_width=0.75)
add_text(s, 6.4, 5.62, 6.1, 0.5, "Совет: сначала сформулируй вопрос, потом тяни карты. Без вопроса — просто красивые картинки.", size=12, color=GOLD_L, font="Calibri")
footer(s)

# ============================================================
# СЛАЙД 4 — Руны
# ============================================================
s = prs.slides.add_slide(BLANK)
set_bg(s)
header(s, 4, "инструмент №2", "Руны: 24 знака севера", "Письменность, которая стала языком судьбы")
add_image(s, "runes.jpg", 7.6, 0.6, 5.1, 2.9)
bullet_box(s, 0.6, 2.4, 6.6, 3.4, [
    ("Старший Футарк — ", "24 руны, три группы (атта) по восемь. Самая древняя система, ~150–800 годы."),
    ("Примеры: ", "Феху — богатство, Уруз — сила, Ансуз — знание, Райдо — путь, Гебо — дар и партнёрство."),
    ("Расклады: ", "одна руна — быстрый совет; три руны — прошлое / настоящее / будущее; Кельтский крест — глубокий разбор."),
], size=13.5)
add_shape(s, 0.6, 5.9, 12.13, 0.85, fill_color=BG2, line_color=GOLD, line_width=0.75)
add_text(s, 0.9, 6.05, 11.5, 0.6, "Руны вытягивают из мешочка или бросают на ткань — случайность считается знаком.", size=13, color=CREAM, align=PP_ALIGN.CENTER, font="Calibri", italic=True)
footer(s)

# ============================================================
# СЛАЙД 5 — Астрология и нумерология
# ============================================================
s = prs.slides.add_slide(BLANK)
set_bg(s)
header(s, 5, "инструмент №3", "Астрология и нумерология", "Когда ответ ищут в звёздах и числах")
add_image(s, "astro.jpg", 0.6, 2.3, 5.2, 3.0)
card(s, 6.2, 2.3, 3.15, 2.0, "Астрология", "Планеты, знаки зодиака, натальная карта по дате и времени рождения. Вопросы: характер, совместимость, периоды жизни.", body_size=11.5)
card(s, 9.55, 2.3, 3.15, 2.0, "Нумерология", "Числа даты рождения: число жизненного пути, судьбы, имени. Вопросы: предназначение, сильные стороны, циклы.", body_size=11.5)
bullet_box(s, 6.2, 4.6, 6.5, 1.4, [
    "Гороскоп в газете — упрощение. Серьёзная астрология строится на точной карте неба.",
    "Нумерология — игра с числами: сложение цифр даты даёт «твой» код.",
], size=12.5)
footer(s)

# ============================================================
# СЛАЙД 6 — Народные гадания
# ============================================================
s = prs.slides.add_slide(BLANK)
set_bg(s)
header(s, 6, "инструмент №4", "Народные гадания", "То, что делали бабушки — и что до сих пор делают")
add_image(s, "folk.jpg", 7.6, 0.6, 5.1, 2.9)
cards = [
    ("Кофейная гуща", "Пьют кофе, переворачивают чашку, читают фигуры на дне. Свободные ассоциации."),
    ("Воск и вода", "Льют растопленный воск в воду, смотрят на застывшую форму — что напоминает?"),
    ("Сны и зеркало", "Сонник, гадание в зеркале в полночь, на суженого, на святки."),
    ("И-Цзин и Ифа", "Китай: монеты и 64 гексаграммы. Африка: Ифа на раковинах каури — жреческая традиция."),
]
x = 0.6
for t, b in cards:
    card(s, x, 2.5, 2.95, 2.2, t, b, title_size=14, body_size=11.5)
    x += 3.1
add_text(s, 0.6, 5.1, 12.13, 0.6, "Общее у всех народных способов: нет жёсткого «правильного» ответа — важна твоя реакция и ассоциация.", size=13, color=MUTED, align=PP_ALIGN.CENTER, font="Calibri", italic=True)
footer(s)

# ============================================================
# СЛАЙД 7 — Ритуал
# ============================================================
s = prs.slides.add_slide(BLANK)
set_bg(s)
header(s, 7, "практика", "Как проходит гадание: 5 шагов", "От вопроса до толкования — без суеты")
add_image(s, "ritual.jpg", 0.6, 2.3, 5.2, 3.0)
steps = [
    ("1. Вопрос. ", "Чётко и конкретно: «Что мне важно учесть при выборе?» вместо «Что будет?»."),
    ("2. Настройка. ", "Пауза, дыхание, тишина. Без спешки — иначе ответ будет шумом."),
    ("3. Инструмент. ", "Карты, руны, кости, монеты — что ближе именно тебе."),
    ("4. Расклад. ", "Вытягиваешь / бросаешь / раскладываешь по позициям."),
    ("5. Толкование. ", "Сначала — что чувствуешь ты, потом — что говорит традиция."),
]
bullet_box(s, 6.2, 2.3, 6.5, 3.2, steps, size=13)
footer(s)

# ============================================================
# СЛАЙД 8 — Расклады
# ============================================================
s = prs.slides.add_slide(BLANK)
set_bg(s)
header(s, 8, "практика", "Популярные расклады", "От быстрого ответа до глубокого разбора")
card(s, 0.6, 2.4, 3.9, 3.4, "Одна карта / руна", "Быстрый ответ на конкретный вопрос.\n\n• Что сейчас главное?\n• На что обратить внимание?\n• Совет на день", body_size=12)
card(s, 4.7, 2.4, 3.9, 3.4, "Три карты / руны", "Классика жанра.\n\n• Прошлое — корень ситуации\n• Настоящее — что происходит\n• Будущее — куда ведёт курс", body_size=12)
card(s, 8.8, 2.4, 3.9, 3.4, "Кельтский крест", "10 позиций, самый подробный.\n\n• Ситуация, вызов, основа, прошлое, цель, будущее, ты, окружение, надежды и страхи, итог", body_size=12)
add_text(s, 0.6, 6.1, 12.13, 0.5, "Чем сложнее расклад — тем важнее вопрос. Не делай «Кельтский крест» ради шутки.", size=13, color=GOLD_L, align=PP_ALIGN.CENTER, font="Calibri")
footer(s)

# ============================================================
# СЛАЙД 9 — Психология
# ============================================================
s = prs.slides.add_slide(BLANK)
set_bg(s)
header(s, 9, "почему мы верим", "Психология гадания", "Три эффекта, которые работают на нас")
card(s, 0.6, 2.4, 3.9, 3.6, "Эффект Барнума", "1948–49, психолог Бертрам Форер: всем студентам раздали одинаковый «личный» гороскоп. Средняя оценка точности — 4,3 из 5.\n\nОбщие фразы кажутся очень личными.", body_size=11.5)
card(s, 4.7, 2.4, 3.9, 3.6, "Подтверждение", "Сбывшееся запоминаем, несбывшееся — забываем.\n\n«Мне же предсказали!» — работает только на совпадениях. Статистику никто не ведёт.", body_size=11.5)
card(s, 8.8, 2.4, 3.9, 3.6, "Иллюзия контроля", "В неопределённости хочется опоры.\n\nГадание даёт ощущение: «я предупреждён — значит, вооружён». Даже если это просто пауза и поддержка.", body_size=11.5)
footer(s)

# ============================================================
# СЛАЙД 10 — Сегодня
# ============================================================
s = prs.slides.add_slide(BLANK)
set_bg(s)
header(s, 10, "сегодня", "Гадание в 2026 году", "От салонов Ленорман — до Telegram-ботов")
bullet_box(s, 0.6, 2.4, 6.6, 3.4, [
    ("Соцсети и боты. ", "Ежедневные карты дня, руны в сторис, астроподкасты. Гадание стало привычкой, как погода."),
    ("Самопознание. ", "Многие используют Таро как дневник и инструмент рефлексии, а не как «предсказание»."),
    ("Эстетика. ", "Dark academia, witchy-стиль, свечи и кристаллы — гадание как атмосфера и творчество."),
], size=14)
add_image(s, "hero.jpg", 7.6, 2.4, 5.1, 2.9)
add_shape(s, 0.6, 5.9, 12.13, 0.85, fill_color=BG2, line_color=GOLD, line_width=0.75)
add_text(s, 0.9, 6.05, 11.5, 0.6, "Главный сдвиг: от «скажи, что будет» — к «помоги мне понять, что я хочу».", size=14, bold=True, color=GOLD_L, align=PP_ALIGN.CENTER, font="Georgia")
footer(s)

# ============================================================
# СЛАЙД 11 — Польза и границы
# ============================================================
s = prs.slides.add_slide(BLANK)
set_bg(s)
header(s, 11, "честно", "Польза и границы", "Что гадание может — и чего не может")
card(s, 0.6, 2.4, 5.9, 3.6, "✓  Польза", "• Пауза перед решением\n• Разговор о чувствах через символы\n• Новая точка зрения на ситуацию\n• Творчество и игра воображения\n• Поддержка в трудный момент", body_size=12.5)
card(s, 6.8, 2.4, 5.9, 3.6, "✕  Границы", "• Не заменяет врача, юриста, финансиста\n• Не даёт точную дату и гарантию\n• Не решает за другого человека\n• Не отменяет факты и ответственность\n\nПравило: гадание — для размышления, решение — за тобой.", body_size=12.5)
footer(s)

# ============================================================
# СЛАЙД 12 — Итог
# ============================================================
s = prs.slides.add_slide(BLANK)
set_bg(s)
header(s, 12, "итог", "Гадание — это зеркало", "Символы не знают будущего. Они помогают задать себе честные вопросы.")
bullet_box(s, 0.6, 2.5, 7.2, 2.8, [
    "Таро, руны, звёзды и народные способы — разные языки для одного: понять себя.",
    "Сила гадания — не в «предсказании», а в паузе, ассоциации и разговоре с собой.",
    "Относись к нему как к игре и рефлексии — и оно будет работать на тебя.",
], size=14)
add_shape(s, 0.6, 5.3, 7.2, 1.0, fill_color=BG2, line_color=GOLD, line_width=0.75)
add_text(s, 0.9, 5.45, 6.6, 0.7, "Вопрос залу: а ты когда-нибудь гадал(а)? Что выпало — и что ты в этом услышал(а)?", size=14, bold=True, color=GOLD_L, font="Georgia")
add_image(s, "tarot.jpg", 8.2, 2.5, 4.5, 2.6)
add_text(s, 0.6, 6.55, 12.13, 0.4, "Источники: Википедия «Эффект Барнума»; Lifehacker «Почему умные люди верят в гороскопы»; Ethnomir «Способы гаданий»; SajuWiki «Гадание на рунах». Картинки нарисованы специально для этой презентации.", size=9, color=MUTED, font="Calibri")
footer(s)

prs.save(OUT)
print(f"Saved: {OUT}  slides={len(prs.slides)}")
