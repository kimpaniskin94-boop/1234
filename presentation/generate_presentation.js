const pptxgen = require('pptxgenjs');
const path = require('path');

const pptx = new pptxgen();
pptx.layout = 'LAYOUT_WIDE';
pptx.author = 'Сивачева Вероника Андреевна';
pptx.subject = 'Учебная практика ПМ.05 «Теория русского языка»';
pptx.title = 'Способы образования новых слов в русском языке';
pptx.company = 'Агинский педагогический колледж имени Базара Ринчино';
pptx.lang = 'ru-RU';
pptx.theme = {
  headFontFace: 'Arial',
  bodyFontFace: 'Arial',
  lang: 'ru-RU',
};
pptx.defineLayout({ name: 'CUSTOM_WIDE', width: 13.333333, height: 7.5 });
pptx.layout = 'CUSTOM_WIDE';
pptx.writeOptions = { compression: true };

const W = 13.333333;
const H = 7.5;
const FONT = 'Arial';
const C = {
  bg: 'F6F8FB',
  white: 'FFFFFF',
  navy: '142B46',
  navy2: '203F62',
  ink: '1D2E43',
  muted: '617287',
  pale: 'E7EDF3',
  border: 'DCE4EC',
  yellow: 'F2C94C',
  yellowPale: 'FFF7DA',
  green: '278451',
  greenPale: 'EAF5EE',
  blue: '2463A5',
  bluePale: 'EAF1F9',
  orange: 'D8792B',
  orangePale: 'FFF1E4',
  gray: '909BA8',
  grayPale: 'EEF1F4',
  whiteText: 'F8FAFC',
};

function box(slide, x, y, w, h, opts = {}) {
  const type = opts.round ? pptx.ShapeType.roundRect : pptx.ShapeType.rect;
  const fill = opts.fill || C.white;
  const line = opts.line || fill;
  slide.addShape(type, {
    x, y, w, h,
    rectRadius: opts.radius,
    fill: { color: fill, transparency: opts.transparency || 0 },
    line: { color: line, width: opts.lineWidth == null ? 0.7 : opts.lineWidth },
    ...(opts.extra || {}),
  });
}

function line(slide, x1, y1, x2, y2, color = C.border, width = 1) {
  slide.addShape(pptx.ShapeType.line, {
    x: x1, y: y1, w: x2 - x1, h: y2 - y1,
    line: { color, width, beginArrowType: 'none', endArrowType: 'none' },
  });
}

function txt(slide, content, x, y, w, h, opts = {}) {
  slide.addText(content, {
    x, y, w, h,
    fontFace: opts.fontFace || FONT,
    fontSize: opts.fontSize == null ? 14 : opts.fontSize,
    color: opts.color || C.ink,
    bold: !!opts.bold,
    italic: !!opts.italic,
    align: opts.align || 'left',
    valign: opts.valign || 'mid',
    margin: opts.margin == null ? 0 : opts.margin,
    breakLine: false,
    paraSpaceAfterPt: 0,
    charSpacing: opts.charSpacing,
    transparency: opts.transparency,
    isTextBox: true,
    fit: opts.fit,
    ...(opts.extra || {}),
  });
}

function rich(slide, parts, x, y, w, h, opts = {}) {
  const runs = parts.map((p) => ({
    text: p.text,
    options: {
      color: p.color || C.ink,
      bold: !!p.bold,
      italic: !!p.italic,
      fontFace: p.fontFace || FONT,
      fontSize: p.fontSize,
      breakLine: !!p.breakLine,
      underline: !!p.underline,
    },
  }));
  slide.addText(runs, {
    x, y, w, h,
    fontFace: opts.fontFace || FONT,
    fontSize: opts.fontSize == null ? 14 : opts.fontSize,
    color: opts.color || C.ink,
    bold: !!opts.bold,
    align: opts.align || 'left',
    valign: opts.valign || 'mid',
    margin: opts.margin == null ? 0 : opts.margin,
    breakLine: false,
    paraSpaceAfterPt: 0,
    fit: opts.fit,
    ...(opts.extra || {}),
  });
}

function baseSlide(title, subtitle, number) {
  const slide = pptx.addSlide();
  slide.background = { color: C.bg };
  box(slide, 0, 0, W, H, { fill: C.bg, line: C.bg, lineWidth: 0.1 });
  txt(slide, 'ПМ.05  ·  ТЕОРИЯ РУССКОГО ЯЗЫКА', 0.66, 0.28, 7.0, 0.2, {
    fontSize: 9.2, bold: true, color: C.muted, charSpacing: 1.15,
  });
  txt(slide, title, 0.66, 0.57, 12.0, 0.52, {
    fontSize: 26, bold: true, color: C.navy,
  });
  if (subtitle) {
    txt(slide, subtitle, 0.67, 1.15, 11.95, 0.26, {
      fontSize: 12.3, color: C.muted,
    });
  }
  box(slide, 0.66, 1.57, 0.48, 0.045, { fill: C.yellow, line: C.yellow, lineWidth: 0.1 });
  box(slide, 1.24, 1.585, 11.43, 0.018, { fill: C.border, line: C.border, lineWidth: 0.1 });
  line(slide, 0.66, 7.04, 12.68, 7.04, C.border, 0.7);
  txt(slide, 'СИВАЧЕВА В. А.  ·  ГРУППА 622', 0.66, 7.11, 5.5, 0.18, {
    fontSize: 8.2, color: C.muted, bold: true, charSpacing: 0.5,
  });
  txt(slide, `${String(number).padStart(2, '0')}  /  20`, 11.4, 7.10, 1.28, 0.2, {
    fontSize: 8.5, color: C.navy, bold: true, align: 'right', charSpacing: 0.6,
  });
  return slide;
}

function addNote(slide, text) {
  slide.addNotes(text);
}

function chip(slide, label, x, y, w, h, fill, color, fontSize = 9.5) {
  box(slide, x, y, w, h, { fill, line: fill, round: true, lineWidth: 0.4 });
  txt(slide, label, x + 0.06, y + 0.005, w - 0.12, h - 0.01, {
    fontSize, color, bold: true, align: 'center', charSpacing: 0.3,
  });
}

function addTaskRow(slide, x, y, w, number, label) {
  box(slide, x, y, w, 0.94, { fill: C.white, line: C.border, round: true });
  box(slide, x + 0.18, y + 0.18, 0.55, 0.55, { fill: C.yellowPale, line: C.yellowPale, round: true, lineWidth: 0.3 });
  txt(slide, String(number).padStart(2, '0'), x + 0.18, y + 0.18, 0.55, 0.55, {
    fontSize: 13, bold: true, color: C.navy, align: 'center',
  });
  txt(slide, label, x + 0.9, y + 0.11, w - 1.12, 0.72, {
    fontSize: 16, color: C.ink,
  });
}

// 1. Титульный слайд
{
  const slide = pptx.addSlide();
  slide.background = { color: C.bg };
  box(slide, 0, 0, W, H, { fill: C.bg, line: C.bg, lineWidth: 0.1 });
  box(slide, 0, 0, 4.15, H, { fill: C.navy, line: C.navy, lineWidth: 0.1 });
  box(slide, 4.15, 0, 0.075, H, { fill: C.yellow, line: C.yellow, lineWidth: 0.1 });
  txt(slide, 'АГИНСКИЙ\nПЕДАГОГИЧЕСКИЙ\nКОЛЛЕДЖ ИМЕНИ\nБАЗАРА РИНЧИНО', 0.62, 0.74, 2.95, 1.55, {
    fontSize: 17.5, color: C.whiteText, bold: true, charSpacing: 0.7,
  });
  box(slide, 0.62, 2.59, 0.78, 0.05, { fill: C.yellow, line: C.yellow, lineWidth: 0.1 });
  txt(slide, 'УЧЕБНАЯ ПРАКТИКА', 0.62, 2.92, 2.95, 0.3, {
    fontSize: 11.5, color: 'C6D4E2', bold: true, charSpacing: 1.2,
  });
  txt(slide, 'ПМ.05', 0.62, 3.38, 2.95, 0.48, {
    fontSize: 29, color: C.whiteText, bold: true,
  });
  txt(slide, 'ТЕОРИЯ РУССКОГО ЯЗЫКА', 0.62, 3.95, 2.95, 0.58, {
    fontSize: 13.5, color: C.whiteText, bold: true,
  });
  txt(slide, 'АГИНСКОЕ', 0.62, 6.67, 2.0, 0.25, {
    fontSize: 10.5, color: 'C6D4E2', bold: true, charSpacing: 1.4,
  });
  txt(slide, 'ПМ.05  ·  ТЕОРИЯ РУССКОГО ЯЗЫКА', 4.92, 0.58, 7.6, 0.25, {
    fontSize: 10.5, color: C.muted, bold: true, charSpacing: 1.3,
  });
  txt(slide, 'СПОСОБЫ ОБРАЗОВАНИЯ', 4.92, 1.28, 7.75, 0.65, {
    fontSize: 32, color: C.navy, bold: true,
  });
  txt(slide, 'НОВЫХ СЛОВ', 4.92, 1.99, 7.75, 0.7, {
    fontSize: 39, color: C.navy, bold: true,
  });
  box(slide, 4.95, 2.91, 1.12, 0.06, { fill: C.yellow, line: C.yellow, lineWidth: 0.1 });
  txt(slide, 'в русском языке', 4.93, 3.15, 7.5, 0.45, {
    fontSize: 22, color: C.muted,
  });
  line(slide, 4.93, 4.02, 12.68, 4.02, C.border, 0.9);
  txt(slide, 'Сивачева Вероника Андреевна', 4.93, 4.33, 7.7, 0.4, {
    fontSize: 19, color: C.navy, bold: true,
  });
  txt(slide, 'Группа 622', 4.93, 4.84, 7.4, 0.32, {
    fontSize: 15.5, color: C.ink,
  });
  txt(slide, '44.02.01 «Преподавание в начальных классах»', 4.93, 5.22, 7.7, 0.4, {
    fontSize: 15, color: C.muted,
  });
  txt(slide, 'Агинское  ·  2026', 4.93, 6.43, 7.4, 0.3, {
    fontSize: 12.5, color: C.navy, bold: true, charSpacing: 0.6,
  });
  addNote(slide, 'В своей защите я представляю результаты учебной практики по ПМ.05 «Теория русского языка». Тема работы — способы образования новых слов в русском языке.');
}

// 2. План защиты
{
  const slide = baseSlide('План защиты', 'Ключевые этапы выступления', 2);
  const items = [
    'Цель и задачи',
    'Способы словообразования',
    'Мини-исследование языкового материала',
    'Глоссарий по фонетике',
    'Анализ учебника «Перспектива»',
    'Выводы',
  ];
  const xPositions = [0.66, 6.82];
  const yPositions = [1.92, 3.51, 5.10];
  items.forEach((label, i) => {
    const x = xPositions[i % 2];
    const y = yPositions[Math.floor(i / 2)];
    box(slide, x, y, 5.85, 1.34, { fill: C.white, line: C.border, round: true });
    box(slide, x + 0.22, y + 0.29, 0.63, 0.63, { fill: C.yellowPale, line: C.yellowPale, round: true, lineWidth: 0.3 });
    txt(slide, String(i + 1).padStart(2, '0'), x + 0.22, y + 0.29, 0.63, 0.63, {
      fontSize: 14, bold: true, color: C.navy, align: 'center',
    });
    txt(slide, label, x + 1.08, y + 0.14, 4.48, 1.05, {
      fontSize: label.length > 27 ? 17 : 19, color: C.navy, bold: true,
    });
  });
  addNote(slide, 'Сначала я обозначу цель и задачи практики, затем покажу способы словообразования и отобранный языковой материал. Завершат выступление глоссарий по фонетике, анализ учебника «Перспектива» и выводы.');
}

// 3. Цель и задачи
{
  const slide = baseSlide('Цель и задачи практики', 'От понимания морфем — к классификации способов словообразования', 3);
  box(slide, 0.66, 1.96, 4.05, 4.65, { fill: C.navy, line: C.navy, round: true, lineWidth: 0.1 });
  txt(slide, 'ЦЕЛЬ', 0.96, 2.27, 3.4, 0.3, { fontSize: 11, color: C.yellow, bold: true, charSpacing: 1.4 });
  txt(slide, 'Выяснить, с помощью каких морфем образуются новые слова, и научиться определять способы словообразования.', 0.96, 2.75, 3.42, 2.78, {
    fontSize: 20, color: C.whiteText, bold: true,
  });
  box(slide, 0.96, 5.87, 0.58, 0.045, { fill: C.yellow, line: C.yellow, lineWidth: 0.1 });
  txt(slide, 'ЗАДАЧИ', 5.04, 2.03, 2.0, 0.3, { fontSize: 11, color: C.muted, bold: true, charSpacing: 1.4 });
  const tasks = [
    'Подобрать примеры языковых явлений',
    'Распределить примеры по способам образования',
    'Подготовить глоссарий по фонетике',
    'Рассмотреть тему в учебнике для начальной школы',
  ];
  tasks.forEach((task, i) => addTaskRow(slide, 5.04, 2.48 + i * 1.02, 7.62, i + 1, task));
  addNote(slide, 'Цель практики объединяет теоретическую и прикладную части: нужно увидеть, какие морфемы участвуют в создании слова, и научиться устанавливать способ образования. Для этого я подобрала примеры, распределила их, подготовила глоссарий и рассмотрела школьный учебник.');
}

// 4. Компетенции
{
  const slide = baseSlide('Компетенции', 'Компетенции, проявившиеся при выполнении заданий практики', 4);
  const x = 0.66, y = 1.98, w = 12.01;
  box(slide, x, y, w, 0.54, { fill: C.navy, line: C.navy, round: true, lineWidth: 0.1 });
  txt(slide, 'КОД', x + 0.22, y + 0.05, 1.42, 0.42, { fontSize: 10, color: C.whiteText, bold: true, charSpacing: 1 });
  txt(slide, 'СОДЕРЖАНИЕ КОМПЕТЕНЦИИ', x + 1.84, y + 0.05, 9.85, 0.42, { fontSize: 10, color: C.whiteText, bold: true, charSpacing: 1 });
  const rows = [
    ['ОК 01', 'Выбирать способы решения задач профессиональной деятельности'],
    ['ОК 02', 'Использовать современные средства поиска, анализа и интерпретации информации'],
    ['ОК 04', 'Взаимодействовать и работать в коллективе и команде'],
    ['ПК 5.1', 'Анализировать и систематизировать факты родного языка'],
    ['ПК 5.2', 'Оценивать и интерпретировать языковые явления с точки зрения литературных норм'],
  ];
  rows.forEach((row, i) => {
    const ry = 2.63 + i * 0.77;
    box(slide, x, ry, w, 0.68, { fill: C.white, line: C.border, round: true });
    chip(slide, row[0], x + 0.16, ry + 0.12, 1.32, 0.43, i < 3 ? C.bluePale : C.yellowPale, C.navy, 11.3);
    txt(slide, row[1], x + 1.78, ry + 0.07, 9.95, 0.53, {
      fontSize: 14.4, color: C.ink,
    });
  });
  addNote(slide, 'Общие компетенции связаны с выбором решений, работой с информацией и взаимодействием в команде. Профессиональные компетенции проявились в анализе языковых фактов и оценке языковых явлений с точки зрения литературной нормы.');
}

// 5. Источники и метод
{
  const slide = baseSlide('Источники и метод исследования', 'В работе использованы только материалы, указанные в дневнике практики', 5);
  const leftX = 0.66, rightX = 6.83, top = 1.98, panelH = 4.72;
  box(slide, leftX, top, 5.86, panelH, { fill: C.white, line: C.border, round: true });
  box(slide, rightX, top, 5.84, panelH, { fill: C.white, line: C.border, round: true });
  txt(slide, 'ИСТОЧНИКИ', leftX + 0.24, top + 0.19, 5.3, 0.28, { fontSize: 10.3, color: C.muted, bold: true, charSpacing: 1.2 });
  const sources = [
    '«Русский язык», 3 класс — В. П. Канакина и В. Г. Горецкий',
    '«Русский родной язык», 4 класс — О. М. Александрова',
    'Рассказы В. Драгунского',
  ];
  sources.forEach((source, i) => {
    const sy = top + 0.68 + i * 1.08;
    box(slide, leftX + 0.22, sy, 5.42, 0.91, { fill: i === 0 ? C.bluePale : C.bg, line: C.border, round: true });
    box(slide, leftX + 0.39, sy + 0.19, 0.34, 0.34, { fill: i === 0 ? C.blue : C.yellow, line: i === 0 ? C.blue : C.yellow, round: true, lineWidth: 0.2 });
    txt(slide, String(i + 1), leftX + 0.39, sy + 0.19, 0.34, 0.34, { fontSize: 10, color: i === 0 ? C.white : C.navy, bold: true, align: 'center' });
    txt(slide, source, leftX + 0.88, sy + 0.1, 4.55, 0.7, { fontSize: 14.1, color: C.ink, bold: i === 0 });
  });
  txt(slide, 'МЕТОД', rightX + 0.24, top + 0.19, 5.3, 0.28, { fontSize: 10.3, color: C.muted, bold: true, charSpacing: 1.2 });
  box(slide, rightX + 0.24, top + 0.67, 5.34, 0.85, { fill: C.navy, line: C.navy, round: true, lineWidth: 0.2 });
  txt(slide, 'СПЛОШНАЯ ВЫБОРКА', rightX + 0.47, top + 0.82, 4.9, 0.35, { fontSize: 20, color: C.whiteText, bold: true });
  txt(slide, 'примеров из двух типов материалов', rightX + 0.47, top + 1.18, 4.9, 0.2, { fontSize: 11.5, color: 'D5DFE9' });
  box(slide, rightX + 0.24, top + 1.79, 2.53, 1.12, { fill: C.bluePale, line: C.border, round: true });
  box(slide, rightX + 3.05, top + 1.79, 2.53, 1.12, { fill: C.yellowPale, line: C.border, round: true });
  txt(slide, 'Упражнения\n«Состав слова»', rightX + 0.43, top + 1.93, 2.12, 0.8, { fontSize: 15, color: C.navy, bold: true, align: 'center' });
  txt(slide, 'Тексты\nдля чтения', rightX + 3.24, top + 1.93, 2.12, 0.8, { fontSize: 15, color: C.navy, bold: true, align: 'center' });
  txt(slide, '+', rightX + 2.72, top + 2.13, 0.33, 0.4, { fontSize: 23, color: C.yellow, bold: true, align: 'center' });
  line(slide, rightX + 2.91, top + 3.02, rightX + 2.91, top + 3.34, C.yellow, 2);
  box(slide, rightX + 0.94, top + 3.48, 3.96, 0.82, { fill: C.greenPale, line: C.border, round: true });
  txt(slide, 'Языковой материал для анализа', rightX + 1.12, top + 3.64, 3.6, 0.46, { fontSize: 15.2, color: C.green, bold: true, align: 'center' });
  addNote(slide, 'В качестве источников использовались учебник «Русский язык» для 3 класса В. П. Канакиной и В. Г. Горецкого, учебник «Русский родной язык» для 4 класса О. М. Александровой и рассказы В. Драгунского. Метод — сплошная выборка примеров из упражнений по теме «Состав слова» и текстов для чтения; издательства и годы издания не указываю.');
}

// 6. Языковой материал — все 16 примеров
{
  const slide = baseSlide('Языковой материал', 'В выборку включено 16 примеров из материалов практики', 6);
  const groups = [
    [
      'лес → лесник', 'ходить → уходить', 'дом → домик', 'писать → написать',
      'зима → зимний', 'белый → беленький', 'окно → подоконник', 'дорога → придорожный',
    ],
    [
      'берёза → подберёзовик', 'самолёт', 'пароход', 'снегопад',
      'читать → читатель', 'вода → водичка', 'ехать → приехать', 'море → морской',
    ],
  ];
  const xs = [0.66, 6.82];
  groups.forEach((items, g) => {
    const x = xs[g];
    box(slide, x, 1.98, 5.85, 4.72, { fill: C.white, line: C.border, round: true });
    chip(slide, g === 0 ? '01—08' : '09—16', x + 0.22, 2.15, 0.95, 0.32, C.yellowPale, C.navy, 9.2);
    txt(slide, g === 0 ? 'ПРИМЕРЫ 1–8' : 'ПРИМЕРЫ 9–16', x + 1.34, 2.13, 3.95, 0.34, { fontSize: 10, color: C.muted, bold: true, charSpacing: 0.9 });
    line(slide, x + 0.22, 2.58, x + 5.62, 2.58, C.border, 0.8);
    items.forEach((item, i) => {
      const ry = 2.65 + i * 0.49;
      if (i % 2 === 0) box(slide, x + 0.14, ry, 5.57, 0.44, { fill: 'FAFBFC', line: 'FAFBFC', round: true, lineWidth: 0.1 });
      txt(slide, String(g * 8 + i + 1).padStart(2, '0'), x + 0.28, ry + 0.04, 0.4, 0.35, { fontSize: 10.3, color: C.gray, bold: true });
      if (item.includes('→')) {
        const [src, dst] = item.split('→').map(v => v.trim());
        rich(slide, [
          { text: src, color: C.ink },
          { text: '  →  ', color: C.yellow, bold: true },
          { text: dst, color: C.navy, bold: true },
        ], x + 0.83, ry + 0.03, 4.68, 0.37, { fontSize: 15.3 });
      } else {
        txt(slide, item, x + 0.83, ry + 0.03, 4.68, 0.37, { fontSize: 15.3, color: C.navy, bold: true });
      }
    });
  });
  addNote(slide, 'Всего отобрано шестнадцать примеров. В перечень входят пары исходного и образованного слова, а также три сложных слова, записанные в дневнике без исходной пары: «самолёт», «пароход» и «снегопад».');
}

// 7. Четыре способа
{
  const slide = baseSlide('Четыре способа словообразования', 'Обзорная схема: меняется состав слова или соединяются основы', 7);
  const items = [
    { title: 'Приставочный', desc: 'Новое слово образуется с помощью приставки.', formula: 'приставка + основа', color: C.green, pale: C.greenPale },
    { title: 'Суффиксальный', desc: 'Новое слово образуется с помощью суффикса.', formula: 'основа + суффикс', color: C.orange, pale: C.orangePale },
    { title: 'Приставочно-суффиксальный', desc: 'При образовании используются обе морфемы.', formula: 'приставка + корень + суффикс', color: C.navy2, pale: C.bluePale },
    { title: 'Сложение', desc: 'Соединяются основы или корни.', formula: 'основа / корень + основа / корень', color: C.navy, pale: C.yellowPale },
  ];
  items.forEach((it, i) => {
    const col = i % 2, row = Math.floor(i / 2);
    const x = 0.66 + col * 6.16;
    const y = 1.98 + row * 2.35;
    box(slide, x, y, 5.85, 2.08, { fill: C.white, line: C.border, round: true });
    box(slide, x, y, 0.11, 2.08, { fill: it.color, line: it.color, lineWidth: 0.1 });
    chip(slide, `0${i + 1}`, x + 0.27, y + 0.23, 0.58, 0.36, it.pale, it.color, 10.5);
    txt(slide, it.title, x + 1.02, y + 0.18, 4.5, 0.45, { fontSize: it.title.length > 23 ? 17.2 : 19, color: C.navy, bold: true });
    txt(slide, it.desc, x + 0.29, y + 0.79, 5.17, 0.47, { fontSize: 14.4, color: C.ink });
    line(slide, x + 0.29, y + 1.38, x + 5.52, y + 1.38, C.border, 0.75);
    txt(slide, it.formula, x + 0.29, y + 1.5, 5.17, 0.35, { fontSize: 12.5, color: it.color, bold: true });
  });
  addNote(slide, 'В работе рассматриваются четыре способа: приставочный, суффиксальный, приставочно-суффиксальный и сложение. В первых трёх случаях к основе или корню добавляются морфемы, а при сложении объединяются основы либо корни.');
}

// 8. Приставочный способ
{
  const slide = baseSlide('Приставочный способ', 'Приставка выделена зелёным; исходная основа остаётся узнаваемой', 8);
  box(slide, 0.66, 1.98, 3.0, 4.68, { fill: C.navy, line: C.navy, round: true, lineWidth: 0.1 });
  txt(slide, 'ПРИНЦИП', 0.97, 2.28, 2.35, 0.3, { fontSize: 10, color: C.yellow, bold: true, charSpacing: 1.2 });
  txt(slide, 'Новое слово образуется с помощью приставки.', 0.97, 2.83, 2.34, 1.75, { fontSize: 21, color: C.whiteText, bold: true });
  line(slide, 0.97, 4.91, 3.31, 4.91, '49617A', 0.8);
  txt(slide, 'ПРИСТАВКА', 0.97, 5.18, 2.1, 0.28, { fontSize: 10, color: 'D5DFE9', bold: true, charSpacing: 1 });
  chip(slide, 'ЗЕЛЁНЫЙ АКЦЕНТ', 0.97, 5.64, 2.08, 0.46, C.greenPale, C.green, 9.2);
  const examples = [
    ['ходить', 'у', 'ходить', 'у-'],
    ['писать', 'на', 'писать', 'на-'],
    ['ехать', 'при', 'ехать', 'при-'],
  ];
  examples.forEach((e, i) => {
    const y = 2.08 + i * 1.48;
    box(slide, 3.94, y, 8.73, 1.22, { fill: C.white, line: C.border, round: true });
    txt(slide, e[0], 4.24, y + 0.22, 2.08, 0.72, { fontSize: 19, color: C.muted });
    txt(slide, '→', 6.37, y + 0.21, 0.54, 0.74, { fontSize: 23, color: C.yellow, bold: true, align: 'center' });
    rich(slide, [
      { text: e[1], color: C.green, bold: true },
      { text: e[2], color: C.navy, bold: true },
    ], 7.05, y + 0.19, 3.65, 0.55, { fontSize: 25 });
    txt(slide, `приставка ${e[3]}`, 7.08, y + 0.75, 3.8, 0.23, { fontSize: 10.5, color: C.green, bold: true });
  });
  addNote(slide, 'При приставочном способе новое слово образуется добавлением приставки к исходному слову. В примерах «уходить», «написать» и «приехать» приставки у-, на- и при- выделены зелёным.');
}

// 9. Суффиксальный способ
{
  const slide = baseSlide('Суффиксальный способ', 'Корень — синим · суффикс — оранжевым · окончание — серым · ∅ обозначает нулевое окончание', 9);
  box(slide, 0.66, 1.98, 3.0, 4.68, { fill: C.navy, line: C.navy, round: true, lineWidth: 0.1 });
  txt(slide, 'ПРИНЦИП', 0.97, 2.28, 2.35, 0.3, { fontSize: 10, color: C.yellow, bold: true, charSpacing: 1.2 });
  txt(slide, 'Новое слово образуется с помощью суффикса.', 0.97, 2.83, 2.34, 1.75, { fontSize: 21, color: C.whiteText, bold: true });
  line(slide, 0.97, 4.91, 3.31, 4.91, '49617A', 0.8);
  chip(slide, 'СУФФИКС', 0.97, 5.22, 1.42, 0.43, C.orangePale, C.orange, 9.2);
  txt(slide, 'выделен оранжевым', 0.97, 5.81, 2.25, 0.31, { fontSize: 11, color: 'D5DFE9' });
  const examples = [
    { src: 'лес', parts: [{ text: 'лес', color: C.blue, bold: true }, { text: 'ник', color: C.orange, bold: true }, { text: '  ∅', color: C.gray, bold: true }] },
    { src: 'дом', parts: [{ text: 'дом', color: C.blue, bold: true }, { text: 'ик', color: C.orange, bold: true }, { text: '  ∅', color: C.gray, bold: true }] },
    { src: 'зима', parts: [{ text: 'зим', color: C.blue, bold: true }, { text: 'н', color: C.orange, bold: true }, { text: 'ий', color: C.gray, bold: true }] },
    { src: 'белый', parts: [{ text: 'бел', color: C.blue, bold: true }, { text: 'еньк', color: C.orange, bold: true }, { text: 'ий', color: C.gray, bold: true }] },
    { src: 'читать', parts: [{ text: 'чит', color: C.blue, bold: true }, { text: 'а', color: C.orange, bold: true }, { text: 'тель', color: C.orange, bold: true }, { text: '  ∅', color: C.gray, bold: true }] },
  ];
  examples.forEach((e, i) => {
    const y = 1.98 + i * 0.93;
    box(slide, 3.94, y, 8.73, 0.82, { fill: C.white, line: C.border, round: true });
    txt(slide, e.src, 4.22, y + 0.15, 1.72, 0.5, { fontSize: 17.2, color: C.muted });
    txt(slide, '→', 5.93, y + 0.14, 0.45, 0.5, { fontSize: 20, color: C.yellow, bold: true, align: 'center' });
    rich(slide, e.parts, 6.55, y + 0.13, 5.75, 0.54, { fontSize: 20.5 });
  });
  addNote(slide, 'При суффиксальном способе новую лексему образует суффикс, присоединённый к основе. На слайде суффикс выделен оранжевым, корень — синим, а окончание — серым; знак ∅ показывает нулевое окончание.');
}

// 10. Приставочно-суффиксальный способ
{
  const slide = baseSlide('Приставочно-суффиксальный способ', 'Приставка — зелёным · корень — синим · суффикс — оранжевым · окончание — серым', 10);
  txt(slide, 'Новое слово образуется при участии приставки и суффикса.', 0.68, 1.85, 11.9, 0.34, { fontSize: 13.3, color: C.muted });
  const examples = [
    { src: 'окно', parts: [{ text: 'под', color: C.green, bold: true }, { text: 'окон', color: C.blue, bold: true }, { text: 'ник', color: C.orange, bold: true }, { text: '  ∅', color: C.gray, bold: true }] },
    { src: 'дорога', parts: [{ text: 'при', color: C.green, bold: true }, { text: 'дорож', color: C.blue, bold: true }, { text: 'н', color: C.orange, bold: true }, { text: 'ый', color: C.gray, bold: true }] },
    { src: 'берёза', parts: [{ text: 'под', color: C.green, bold: true }, { text: 'берёз', color: C.blue, bold: true }, { text: 'ов', color: C.orange, bold: true }, { text: 'ик', color: C.orange, bold: true }, { text: '  ∅', color: C.gray, bold: true }] },
  ];
  examples.forEach((e, i) => {
    const y = 2.32 + i * 1.43;
    box(slide, 0.66, y, 12.01, 1.19, { fill: C.white, line: C.border, round: true });
    txt(slide, e.src, 0.98, y + 0.2, 2.3, 0.7, { fontSize: 20, color: C.muted });
    txt(slide, '→', 3.18, y + 0.18, 0.55, 0.72, { fontSize: 24, color: C.yellow, bold: true, align: 'center' });
    rich(slide, e.parts, 3.92, y + 0.18, 7.95, 0.72, { fontSize: 23.5 });
  });
  addNote(slide, 'При приставочно-суффиксальном способе в образовании слова участвуют обе словообразовательные морфемы. В примерах «подоконник», «придорожный» и «подберёзовик» зелёным выделена приставка, оранжевым — суффикс, а синим — корень.');
}

// 11. Сложение
{
  const slide = baseSlide('Сложение', 'Соединение основ или корней', 11);
  const items = [
    { word: 'самолёт', parts: ['сам', 'летать'] },
    { word: 'пароход', parts: ['пар', 'ходить'] },
    { word: 'снегопад', parts: ['снег', 'падать'] },
  ];
  items.forEach((it, i) => {
    const x = 0.66 + i * 4.08;
    box(slide, x, 2.03, 3.86, 4.48, { fill: C.white, line: C.border, round: true });
    chip(slide, `0${i + 1}`, x + 0.25, 2.29, 0.58, 0.38, C.yellowPale, C.navy, 10.5);
    txt(slide, 'СОСТАВНОЕ СЛОВО', x + 0.25, 2.86, 3.28, 0.25, { fontSize: 9.4, color: C.muted, bold: true, charSpacing: 0.9 });
    txt(slide, it.word, x + 0.25, 3.42, 3.3, 0.72, { fontSize: 27, color: C.navy, bold: true });
    line(slide, x + 0.25, 4.42, x + 3.58, 4.42, C.border, 0.8);
    rich(slide, [
      { text: it.parts[0], color: C.blue, bold: true },
      { text: '  +  ', color: C.yellow, bold: true },
      { text: it.parts[1], color: C.blue, bold: true },
    ], x + 0.25, 4.75, 3.34, 0.58, { fontSize: 16.5 });
    txt(slide, 'по дневнику практики', x + 0.25, 5.58, 3.3, 0.28, { fontSize: 10.5, color: C.muted });
  });
  addNote(slide, 'При сложении соединяются основы или корни. В дневнике приведены три примера: «самолёт» — сам плюс летать, «пароход» — пар плюс ходить, «снегопад» — снег плюс падать; дополнительных примеров я не добавляю.');
}

function glossaryCard(slide, x, y, w, h, term, definition, simple, example) {
  box(slide, x, y, w, h, { fill: C.white, line: C.border, round: true });
  txt(slide, term, x + 0.22, y + 0.13, w - 0.44, 0.32, { fontSize: 16.2, color: C.navy, bold: true });
  box(slide, x + 0.22, y + 0.55, 0.45, 0.035, { fill: C.yellow, line: C.yellow, lineWidth: 0.1 });
  const rows = [
    ['ОПРЕДЕЛЕНИЕ', definition],
    ['ПРОЩЕ', simple],
    ['ПРИМЕР', example],
  ];
  rows.forEach((r, i) => {
    const ry = y + 0.7 + i * 0.45;
    txt(slide, r[0], x + 0.22, ry + 0.025, 0.98, 0.31, { fontSize: 8.2, color: C.muted, bold: true, charSpacing: 0.25 });
    txt(slide, r[1], x + 1.26, ry, w - 1.48, 0.36, { fontSize: 11.8, color: i === 2 ? C.navy : C.ink, bold: i === 2 });
  });
}

// 12. Глоссарий, часть 1
{
  const slide = baseSlide('Глоссарий по фонетике · 1', 'Формат: термин — определение — простыми словами — пример', 12);
  const items = [
    ['Фонема', 'Минимальная звуковая единица, различающая слова и морфемы.', 'Звук, который может изменить смысл.', 'В «дом» начальная фонема — /д/.'],
    ['Ударение', 'Выделение одного слога в слове.', 'Один слог звучит сильнее других.', 'зАмок — замОк'],
    ['Слог', 'Часть слова, содержащая один гласный звук.', 'В каждом слоге есть гласный.', 'окно → о-кно'],
    ['Транскрипция', 'Условная запись звучания слова.', 'Показывает, как слово произносится.', 'дом → [дом]'],
  ];
  items.forEach((it, i) => {
    const x = 0.66 + (i % 2) * 6.16;
    const y = 1.98 + Math.floor(i / 2) * 2.35;
    glossaryCard(slide, x, y, 5.85, 2.16, ...it);
  });
  addNote(slide, 'В первой части глоссария представлены фонема, ударение, слог и транскрипция. Для каждого термина даны короткое определение, пояснение простыми словами и пример из материала практики.');
}

// 13. Глоссарий, часть 2
{
  const slide = baseSlide('Глоссарий по фонетике · 2', 'Звуковые изменения в речи; спорные транскрипционные записи отмечены отдельно', 13);
  const items = [
    ['Редукция', 'Ослабление безударного гласного звука.', 'Без ударения гласный звучит слабее.', 'вода́: первая «о» без ударения'],
    ['Ассимиляция', 'Уподобление звука соседнему по признаку.', 'Соседние звуки влияют друг на друга.', 'сделать → [зделать] — сверить запись'],
    ['Оглушение', 'Переход звонкого согласного в глухой.', 'На конце слова звонкий может звучать глухо.', 'друг → [друк]'],
    ['Озвончение', 'Переход глухого согласного в звонкий.', 'Перед звонким глухой может озвончаться.', 'сделать → [зделать] — сверить запись'],
  ];
  items.forEach((it, i) => {
    const x = 0.66 + (i % 2) * 6.16;
    const y = 1.98 + Math.floor(i / 2) * 2.35;
    glossaryCard(slide, x, y, 5.85, 2.16, ...it);
  });
  addNote(slide, 'Редукция связана с ослаблением безударных гласных, а ассимиляция — с уподоблением соседних звуков. Оглушение и озвончение описывают изменение звонкости; записи «[зделать]» и «[друк]» использую как упрощённые и при необходимости сверяю с преподавателем.');
}

// 14. Глоссарий, часть 3
{
  const slide = baseSlide('Глоссарий по фонетике · 3', 'Три термина из дневника: определение, простое объяснение и пример', 14);
  const cards = [
    {
      title: 'Интонация',
      def: 'Мелодика речи, темп, паузы и логическое выделение.',
      simple: 'Как звучит высказывание и какой смысл передаёт.',
      example: '«Вопросы?» — вопросительная интонация.',
    },
    {
      title: 'Аккомодация',
      def: 'Взаимное артикуляционное приспособление гласного и соседнего согласного.',
      simple: 'Соседние звуки произносятся с учётом друг друга.',
      example: '«Лес»: мягкий [л’] рядом с гласным; пример сверить с преподавателем.',
    },
    {
      title: 'Аллофон',
      def: 'Позиционный вариант произнесения одной фонемы, не меняющий значение.',
      simple: 'Одна фонема может звучать немного по-разному.',
      example: '«Снег» [к] на конце — «снегопад» [г] перед «о»; запись сверить.',
    },
  ];
  cards.forEach((it, i) => {
    const x = 0.66 + i * 4.08;
    const y = 1.98;
    box(slide, x, y, 3.86, 4.68, { fill: C.white, line: C.border, round: true });
    txt(slide, it.title, x + 0.23, y + 0.2, 3.4, 0.42, { fontSize: 18.3, color: C.navy, bold: true });
    box(slide, x + 0.23, y + 0.72, 0.52, 0.04, { fill: C.yellow, line: C.yellow, lineWidth: 0.1 });
    txt(slide, 'ОПРЕДЕЛЕНИЕ', x + 0.23, y + 1.02, 3.35, 0.2, { fontSize: 8.6, color: C.muted, bold: true, charSpacing: 0.6 });
    txt(slide, it.def, x + 0.23, y + 1.29, 3.34, 0.88, { fontSize: 12.2, color: C.ink });
    txt(slide, 'ПРОСТЫМИ СЛОВАМИ', x + 0.23, y + 2.36, 3.35, 0.2, { fontSize: 8.6, color: C.muted, bold: true, charSpacing: 0.45 });
    txt(slide, it.simple, x + 0.23, y + 2.63, 3.34, 0.72, { fontSize: 12.2, color: C.ink });
    txt(slide, 'ПРИМЕР', x + 0.23, y + 3.54, 3.35, 0.2, { fontSize: 8.6, color: C.muted, bold: true, charSpacing: 0.6 });
    box(slide, x + 0.2, y + 3.82, 3.44, 0.66, { fill: C.yellowPale, line: C.yellowPale, round: true, lineWidth: 0.2 });
    txt(slide, it.example, x + 0.34, y + 3.88, 3.16, 0.54, { fontSize: 10.8, color: C.navy, bold: true });
  });
  addNote(slide, 'Интонация помогает оформить высказывание как вопрос или сообщение. Аккомодация — взаимное приспособление соседних звуков, а аллофон — позиционный вариант фонемы; транскрипционные пояснения на слайде отмечены для сверки.');
}

// 15. Дополнительные термины
{
  const slide = baseSlide('Дополнительные термины глоссария', 'Четыре базовых понятия добавлены сверх записанных в дневнике одиннадцати терминов', 15);
  box(slide, 0.66, 1.91, 12.01, 0.43, { fill: C.yellowPale, line: C.yellowPale, round: true, lineWidth: 0.2 });
  txt(slide, 'ДОБАВЛЕНО ДЛЯ ВЫПОЛНЕНИЯ ТРЕБОВАНИЯ, В ДНЕВНИКЕ НЕ ЗАПИСАНО', 0.9, 1.98, 11.5, 0.27, {
    fontSize: 10.7, color: C.navy, bold: true, align: 'center', charSpacing: 0.65,
  });
  const items = [
    ['Гласный звук', 'При произнесении воздух проходит свободно, без преграды.', 'В «дом» — звук [о].'],
    ['Согласный звук', 'При произнесении воздушная струя встречает преграду.', 'В «дом» — звук [д].'],
    ['Твёрдый и мягкий согласный', 'Твёрдый произносится без смягчения, мягкий — с подъёмом средней части языка.', 'В «окно» [н] твёрдый; в «зимний» [н’] мягкий.'],
    ['Звонкий и глухой согласный', 'Звонкий произносится с голосом, глухой — без голоса.', 'В «дом» [д] звонкий; в «друг» конечный [к] глухой.'],
  ];
  items.forEach((it, i) => {
    const x = 0.66 + (i % 2) * 6.16;
    const y = 2.53 + Math.floor(i / 2) * 2.03;
    box(slide, x, y, 5.85, 1.86, { fill: C.white, line: C.border, round: true });
    txt(slide, it[0], x + 0.22, y + 0.16, 5.38, 0.34, { fontSize: it[0].length > 22 ? 15.2 : 16.4, color: C.navy, bold: true });
    txt(slide, it[1], x + 0.22, y + 0.63, 5.34, 0.52, { fontSize: 11.6, color: C.ink });
    rich(slide, [
      { text: 'Пример  ', color: C.muted, bold: true },
      { text: it[2], color: C.navy, bold: true },
    ], x + 0.22, y + 1.28, 5.35, 0.4, { fontSize: 11.2 });
  });
  addNote(slide, 'Эти четыре термина добавлены отдельно, чтобы выполнить требование к объёму глоссария; в дневнике практики они не записаны. Примеры взяты из уже приведённых слов, чтобы не расширять языковой материал новыми источниками.');
}

// 16. Анализ учебника «Перспектива»
{
  const slide = baseSlide('Анализ учебника «Перспектива»', 'Русский язык · 3 класс · раздел «Состав слова»', 16);
  box(slide, 0.66, 1.98, 4.1, 4.62, { fill: C.navy, line: C.navy, round: true, lineWidth: 0.1 });
  txt(slide, 'УЧЕБНИК', 0.98, 2.32, 3.4, 0.26, { fontSize: 10, color: C.yellow, bold: true, charSpacing: 1.2 });
  txt(slide, '«Перспектива»', 0.98, 2.83, 3.35, 0.59, { fontSize: 25, color: C.whiteText, bold: true });
  txt(slide, 'Русский язык\n3 класс', 0.98, 3.65, 3.3, 1.0, { fontSize: 20, color: C.whiteText });
  box(slide, 0.98, 5.28, 0.58, 0.05, { fill: C.yellow, line: C.yellow, lineWidth: 0.1 });
  txt(slide, 'Раздел «Состав слова»', 0.98, 5.62, 3.3, 0.45, { fontSize: 13.5, color: 'D5DFE9' });
  const rows = [
    ['АВТОРЫ', 'Климанова и Бабушкина'],
    ['РАЗДЕЛ', '«Состав слова»'],
    ['СТРАНИЦА', '[уточнить по учебнику]'],
  ];
  rows.forEach((r, i) => {
    const y = 2.28 + i * 1.17;
    box(slide, 5.11, y, 7.56, 0.94, { fill: C.white, line: C.border, round: true });
    txt(slide, r[0], 5.4, y + 0.15, 1.25, 0.23, { fontSize: 9.5, color: C.muted, bold: true, charSpacing: 0.8 });
    txt(slide, r[1], 6.75, y + 0.12, 5.55, 0.68, { fontSize: 17, color: C.navy, bold: true });
  });
  addNote(slide, 'Для анализа выбран учебник «Русский язык» для 3 класса в линии «Перспектива», авторы — Климанова и Бабушкина, раздел «Состав слова». Страницу и номер упражнения 157 не указываю: в доступных материалах они не подтверждены читаемым изображением, поэтому страницу нужно уточнить по учебнику.');
}

// 17. Образ поезда
{
  const slide = baseSlide('Образ поезда для объяснения состава слова', 'Схема показывает порядок морфем и их роль в слове', 17);
  const y = 2.42;
  // Простая схема из четырёх связанных блоков, без дополнительных элементов метафоры.
  const blocks = [
    { x: 0.72, w: 2.27, fill: C.greenPale, line: 'D5E9DC', title: 'ПРИСТАВКА', titleColor: C.green, body: 'стоит перед корнем' },
    { x: 3.14, w: 3.22, fill: C.navy, line: C.navy, title: 'КОРЕНЬ', titleColor: C.whiteText, body: 'локомотив · главная часть\nсо значением слова' },
    { x: 6.51, w: 2.63, fill: C.orangePale, line: 'F0D7C1', title: 'СУФФИКС', titleColor: C.orange, body: 'после корня · «вагончик»' },
    { x: 9.29, w: 3.31, fill: C.grayPale, line: 'DDE2E7', title: 'ОКОНЧАНИЕ', titleColor: C.gray, body: 'находится в конце слова' },
  ];
  blocks.forEach((b, i) => {
    box(slide, b.x, y, b.w, i === 1 ? 1.55 : 1.35, { fill: b.fill, line: b.line, round: true, lineWidth: 0.8 });
    txt(slide, b.title, b.x + 0.18, y + 0.18, b.w - 0.36, 0.31, { fontSize: 13.4, color: b.titleColor, bold: true, align: 'center', charSpacing: 0.65 });
    txt(slide, b.body, b.x + 0.18, y + 0.62, b.w - 0.36, i === 1 ? 0.72 : 0.49, { fontSize: i === 1 ? 13.1 : 12.5, color: i === 1 ? C.whiteText : C.ink, bold: i === 1, align: 'center' });
  });
  [3.02, 6.39, 9.17].forEach((x) => {
    box(slide, x, y + 0.61, 0.12, 0.12, { fill: C.yellow, line: C.yellow, round: true, lineWidth: 0.1 });
  });
  box(slide, 0.72, 4.62, 11.88, 1.35, { fill: C.white, line: C.border, round: true });
  chip(slide, 'РОЛЬ ОКОНЧАНИЯ', 1.02, 4.91, 1.92, 0.42, C.grayPale, C.gray, 9.2);
  txt(slide, 'Помогает связывать слова и изменяет форму, но не образует новое слово.', 3.2, 4.78, 8.95, 0.82, {
    fontSize: 18.2, color: C.navy, bold: true,
  });
  addNote(slide, 'В этой схеме корень представлен как локомотив и главная часть со значением слова. Приставка стоит перед корнем, суффикс — после корня как «вагончик», а окончание находится в конце и изменяет форму, но не создаёт новое слово.');
}

// 18. Приставочные примеры из практики — все 10
{
  const slide = baseSlide('Приставочный способ: примеры из практики', 'Все 10 примеров; приставка выделена зелёным', 18);
  const examples = [
    ['ехать', 'при', 'ехать'], ['писать', 'на', 'писать'], ['ходить', 'у', 'ходить'], ['лететь', 'по', 'лететь'], ['нести', 'вы', 'нести'],
    ['работать', 'с', 'работать'], ['лить', 'на', 'лить'], ['бежать', 'при', 'бежать'], ['ставить', 'по', 'ставить'], ['прыгнуть', 'пере', 'прыгнуть'],
  ];
  examples.forEach((e, i) => {
    const col = Math.floor(i / 5);
    const row = i % 5;
    const x = 0.66 + col * 6.16;
    const y = 1.98 + row * 0.91;
    box(slide, x, y, 5.85, 0.79, { fill: C.white, line: C.border, round: true });
    txt(slide, e[0], x + 0.18, y + 0.12, 1.55, 0.52, { fontSize: 15.4, color: C.muted });
    txt(slide, '→', x + 1.76, y + 0.11, 0.42, 0.54, { fontSize: 18.5, color: C.yellow, bold: true, align: 'center' });
    rich(slide, [
      { text: e[1], color: C.green, bold: true },
      { text: e[2], color: C.navy, bold: true },
    ], x + 2.27, y + 0.1, 3.35, 0.55, { fontSize: 18 });
  });
  addNote(slide, 'На слайде собраны все десять приставочных примеров из практики. В каждом образованном слове зелёным выделена только приставка; остальная часть слова сохранена как единая основа, чтобы не перегружать перечень дополнительным разбором.');
}

// 19. Суффиксальные примеры из практики — все 10
{
  const slide = baseSlide('Суффиксальный способ: примеры из практики', 'Корень — синим · суффикс — оранжевым · окончание — серым · ∅ — нулевое окончание', 19);
  const examples = [
    ['лес', [{ text: 'лес', color: C.blue, bold: true }, { text: 'ник', color: C.orange, bold: true }, { text: '  ∅', color: C.gray, bold: true }]],
    ['дом', [{ text: 'дом', color: C.blue, bold: true }, { text: 'ик', color: C.orange, bold: true }, { text: '  ∅', color: C.gray, bold: true }]],
    ['кот', [{ text: 'кот', color: C.blue, bold: true }, { text: 'ёнок', color: C.orange, bold: true }, { text: '  ∅', color: C.gray, bold: true }]],
    ['сад', [{ text: 'сад', color: C.blue, bold: true }, { text: 'ов', color: C.orange, bold: true }, { text: 'ник', color: C.orange, bold: true }, { text: '  ∅', color: C.gray, bold: true }]],
    ['зима', [{ text: 'зим', color: C.blue, bold: true }, { text: 'н', color: C.orange, bold: true }, { text: 'ий', color: C.gray, bold: true }]],
    ['стол', [{ text: 'стол', color: C.blue, bold: true }, { text: 'ик', color: C.orange, bold: true }, { text: '  ∅', color: C.gray, bold: true }]],
    ['гриб', [{ text: 'гриб', color: C.blue, bold: true }, { text: 'ник', color: C.orange, bold: true }, { text: '  ∅', color: C.gray, bold: true }]],
    ['море', [{ text: 'мор', color: C.blue, bold: true }, { text: 'як', color: C.orange, bold: true }, { text: '  ∅', color: C.gray, bold: true }]],
    ['рыба', [{ text: 'рыб', color: C.blue, bold: true }, { text: 'н', color: C.orange, bold: true }, { text: 'ый', color: C.gray, bold: true }]],
    ['снег', [{ text: 'снеж', color: C.blue, bold: true }, { text: 'ок', color: C.orange, bold: true }, { text: '  ∅', color: C.gray, bold: true }]],
  ];
  examples.forEach((e, i) => {
    const col = Math.floor(i / 5);
    const row = i % 5;
    const x = 0.66 + col * 6.16;
    const y = 1.98 + row * 0.91;
    box(slide, x, y, 5.85, 0.79, { fill: C.white, line: C.border, round: true });
    txt(slide, e[0], x + 0.18, y + 0.12, 1.55, 0.52, { fontSize: 15.4, color: C.muted });
    txt(slide, '→', x + 1.76, y + 0.11, 0.42, 0.54, { fontSize: 18.5, color: C.yellow, bold: true, align: 'center' });
    rich(slide, e[1], x + 2.27, y + 0.1, 3.4, 0.55, { fontSize: 16.2 });
  });
  addNote(slide, 'Это все десять суффиксальных примеров, записанных для практики. Синим показан корень, оранжевым — словообразовательный суффикс, серым — окончание; нулевое окончание обозначено символом ∅.');
}

// 20. Итоги и заключение
{
  const slide = baseSlide('Итоги и заключение', 'Ключевые результаты учебной практики', 20);
  box(slide, 0.66, 1.98, 6.06, 2.28, { fill: C.white, line: C.border, round: true });
  txt(slide, 'ГЛАВНЫЙ ВЫВОД', 0.94, 2.18, 5.5, 0.25, { fontSize: 10, color: C.muted, bold: true, charSpacing: 1 });
  txt(slide, 'Приставки и суффиксы помогают образовывать новые слова.', 0.94, 2.55, 5.45, 0.62, { fontSize: 17.2, color: C.navy, bold: true });
  txt(slide, 'Окончание изменяет форму слова:', 0.94, 3.26, 5.4, 0.29, { fontSize: 13.5, color: C.ink });
  rich(slide, [
    { text: 'снег', color: C.blue, bold: true },
    { text: '  →  ', color: C.yellow, bold: true },
    { text: 'снег', color: C.blue, bold: true },
    { text: 'а', color: C.gray, bold: true },
    { text: '  →  ', color: C.yellow, bold: true },
    { text: 'снег', color: C.blue, bold: true },
    { text: 'у', color: C.gray, bold: true },
  ], 0.94, 3.62, 5.4, 0.4, { fontSize: 19.5 });

  box(slide, 6.92, 1.98, 5.75, 2.28, { fill: C.bluePale, line: C.border, round: true });
  txt(slide, 'РАБОЧАЯ ТЕТРАДЬ «ПЕРСПЕКТИВА» · 3 КЛАСС', 7.19, 2.19, 5.2, 0.28, { fontSize: 9.6, color: C.muted, bold: true, charSpacing: 0.55 });
  txt(slide, 'Страница 78', 7.19, 2.65, 5.1, 0.37, { fontSize: 19, color: C.navy, bold: true });
  txt(slide, 'Примеры: «пригорка», «кормушка», «фонарик»', 7.19, 3.16, 5.1, 0.65, { fontSize: 15.5, color: C.ink });

  box(slide, 0.66, 4.52, 12.01, 1.14, { fill: C.white, line: C.border, round: true });
  const skills = [
    'Отбирать и классифицировать\nязыковой материал',
    'Составлять\nглоссарий',
    'Анализировать\nучебник',
  ];
  skills.forEach((s, i) => {
    const x = 0.93 + i * 3.93;
    if (i > 0) line(slide, x - 0.19, 4.76, x - 0.19, 5.42, C.border, 0.8);
    box(slide, x, 4.82, 0.34, 0.34, { fill: C.greenPale, line: C.greenPale, round: true, lineWidth: 0.1 });
    txt(slide, '✓', x, 4.82, 0.34, 0.34, { fontSize: 13, color: C.green, bold: true, align: 'center' });
    txt(slide, s, x + 0.48, 4.67, 3.05, 0.64, { fontSize: 13.2, color: C.navy, bold: true });
  });
  txt(slide, 'Спасибо за внимание!', 0.66, 5.94, 8.7, 0.62, { fontSize: 28, color: C.navy, bold: true });
  txt(slide, 'Вопросы?', 9.39, 5.94, 3.28, 0.62, { fontSize: 25, color: C.orange, bold: true, align: 'right' });
  addNote(slide, 'Практика помогла мне научиться отбирать и классифицировать языковой материал, составлять глоссарий и анализировать учебник. В рабочей тетради «Перспектива» за 3 класс на странице 78 приведены примеры «пригорка», «кормушка», «фонарик»; спасибо за внимание, готова ответить на вопросы.');
}

if (pptx._slides.length !== 20) {
  throw new Error(`Ожидалось 20 слайдов, создано: ${pptx._slides.length}`);
}

const output = path.join(__dirname, 'zaschita-praktiki-slovoobrazovanie.pptx');
pptx.writeFile({ fileName: output }).then(() => {
  console.log(`Created ${output} (${pptx._slides.length} slides)`);
}).catch((err) => {
  console.error(err);
  process.exit(1);
});
