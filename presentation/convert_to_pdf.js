const fs = require('fs');
const path = require('path');

// pptx-to-pdf 0.1.3 maps DrawingML's default flat cap to the unsupported
// PDFKit value "flat". Leave the PDF default (butt cap) instead.
const converterEntry = require.resolve('pptx-to-pdf');
const resolverPath = path.join(path.dirname(converterEntry), 'resolver', 'line-resolver.js');
const lineResolver = require(resolverPath);
const originalResolveLine = lineResolver.resolveLineFromXml;
lineResolver.resolveLineFromXml = (...args) => {
  const line = originalResolveLine(...args);
  if (line && line.capType === 'flat') delete line.capType;
  return line;
};

const { convert } = require('pptx-to-pdf');
const inputPath = path.join(__dirname, 'zaschita-praktiki-slovoobrazovanie.pptx');
const outputPath = path.join(__dirname, 'zaschita-praktiki-slovoobrazovanie.pdf');
const dejavuFont = '/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf';

async function main() {
  const options = fs.existsSync(dejavuFont)
    ? {
        fontDirs: ['/usr/share/fonts/truetype/dejavu'],
        fontMap: { Arial: dejavuFont },
      }
    : {};
  const pdf = await convert(fs.readFileSync(inputPath), options);
  fs.writeFileSync(outputPath, pdf);
  console.log(`Created ${outputPath} (${pdf.length} bytes)`);
}

main().catch((error) => {
  console.error(error);
  process.exit(1);
});
