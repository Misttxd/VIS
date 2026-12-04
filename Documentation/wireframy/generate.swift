import AppKit

// Wireframy podle UI/src/pages. Rozměry jsou v bodech, výstup má dvojnásobné rozlišení.
let output = URL(fileURLWithPath: CommandLine.arguments[1], isDirectory: true)
let ink = NSColor(calibratedWhite: 0.14, alpha: 1)
let border = NSColor(calibratedWhite: 0.73, alpha: 1)
let muted = NSColor(calibratedWhite: 0.9, alpha: 1)

func text(_ value: String, _ x: CGFloat, _ y: CGFloat, _ size: CGFloat = 16, bold: Bool = false) {
    var weight = NSFont.Weight.regular
    if bold { weight = .semibold }
    let font = NSFont.systemFont(ofSize: size, weight: weight)
    (value as NSString).draw(at: NSPoint(x: x, y: y), withAttributes: [.font: font, .foregroundColor: ink])
}
func line(_ x: CGFloat, _ y: CGFloat, _ x2: CGFloat, _ y2: CGFloat, color: NSColor = border) {
    color.setStroke()
    let path = NSBezierPath()
    path.move(to: NSPoint(x: x, y: y)); path.line(to: NSPoint(x: x2, y: y2)); path.stroke()
}
func box(_ x: CGFloat, _ y: CGFloat, _ w: CGFloat, _ h: CGFloat, radius: CGFloat = 8, fill: NSColor = .white) {
    let path = NSBezierPath(roundedRect: NSRect(x: x, y: y, width: w, height: h), xRadius: radius, yRadius: radius)
    fill.setFill(); path.fill(); border.setStroke(); path.stroke()
}
func placeholder(_ x: CGFloat, _ y: CGFloat, _ w: CGFloat, _ h: CGFloat) {
    box(x, y, w, h, radius: 5)
    line(x + 6, y + 5, x + w - 6, y + h - 5, color: muted)
    line(x + w - 6, y + 5, x + 6, y + h - 5, color: muted)
}
func field(_ name: String, _ x: CGFloat, _ y: CGFloat, _ w: CGFloat, select: Bool = false, height: CGFloat = 40) {
    text(name, x, y, 14, bold: true)
    placeholder(x, y + 24, w, height)
    if select { text("⌄", x + w - 23, y + 29, 20) }
}
func button(_ title: String, _ x: CGFloat, _ y: CGFloat, _ w: CGFloat, primary: Bool = false) {
    var fill = NSColor.white
    if primary { fill = NSColor(calibratedWhite: 0.91, alpha: 1) }
    box(x, y, w, 40, fill: fill)
    text(title, x + 13, y + 10, 14, bold: primary)
}
func card(_ title: String, _ x: CGFloat, _ y: CGFloat, _ w: CGFloat, _ h: CGFloat, attention: Bool = false) {
    box(x, y, w, h, radius: 16)
    var tx = x + 24
    if attention {
        ink.setFill(); NSBezierPath(ovalIn: NSRect(x: tx, y: y + 30, width: 7, height: 7)).fill(); tx += 16
    }
    text(title, tx, y + 23, 18, bold: true)
}
func rows(_ x: CGFloat, _ y: CGFloat, _ w: CGFloat, count: Int = 3) {
    for n in 0..<count { placeholder(x, y + CGFloat(n) * 42, w, 32) }
}
func header(_ active: String) {
    text("XXXX", 48, 35, 24, bold: true)
    var x: CGFloat = 205
    for tab in ["Sklad", "Suroviny", "Recepty", "Plánování"] {
        var w: CGFloat = 94
        if tab == "Plánování" { w = 114 }
        if tab == active { box(x, 28, w, 40, fill: NSColor(calibratedWhite: 0.9, alpha: 1)) }
        text(tab, x + 13, 38, 16, bold: tab == active); x += w + 4
    }
    placeholder(788, 32, 122, 32)
    button("Odhlásit se", 927, 28, 145)
    line(48, 91, 1072, 91)
}
func render(_ name: String, _ height: Int, draw: () -> Void) {
    let width = 1120
    let rep = NSBitmapImageRep(bitmapDataPlanes: nil, pixelsWide: width * 2, pixelsHigh: height * 2, bitsPerSample: 8, samplesPerPixel: 4, hasAlpha: true, isPlanar: false, colorSpaceName: .deviceRGB, bytesPerRow: 0, bitsPerPixel: 0)!
    rep.size = NSSize(width: width, height: height)
    let image = NSImage(size: rep.size)
    image.addRepresentation(rep)
    NSGraphicsContext.saveGraphicsState()
    NSGraphicsContext.current = NSGraphicsContext(bitmapImageRep: rep)
    let context = NSGraphicsContext.current!.cgContext
    context.translateBy(x: 0, y: CGFloat(height)); context.scaleBy(x: 1, y: -1)
    NSGraphicsContext.current = NSGraphicsContext(cgContext: context, flipped: true)
    NSColor(calibratedWhite: 0.97, alpha: 1).setFill()
    NSRect(x: 0, y: 0, width: width, height: height).fill()
    draw()
    NSGraphicsContext.restoreGraphicsState()
    try! rep.representation(using: .png, properties: [:])!.write(to: output.appendingPathComponent(name + ".png"))
}

render("prihlaseni", 640) {
    card("Přihlášení", 350, 125, 420, 355)
    field("Uživatelské jméno", 374, 195, 372)
    field("Heslo", 374, 282, 372)
    button("Přihlásit se", 374, 380, 372, primary: true)
}
render("sklad", 1090) {
    header("Sklad"); text("Sklad", 48, 124, 40, bold: true)
    card("Spotřebovat do tří dnů", 48, 195, 504, 205, attention: true)
    card("Docházející suroviny", 568, 195, 504, 205, attention: true)
    rows(72, 257, 456); rows(592, 257, 456)
    card("Příjem na sklad", 48, 416, 504, 365)
    field("Surovina", 72, 475, 456)
    field("Kategorie", 72, 555, 220, select: true)
    field("Jednotka", 308, 555, 220, select: true)
    field("Množství", 72, 635, 220)
    field("Expirace", 308, 635, 220)
    button("Přidat na sklad", 72, 718, 456, primary: true)
    card("Odpis ze skladu", 568, 416, 504, 365)
    field("Skladová položka", 592, 475, 456, select: true)
    field("Množství k odpisu", 592, 555, 220)
    button("Odepsat", 828, 579, 220, primary: true)
    card("Aktuální zásoby", 48, 797, 1024, 185)
    rows(72, 857, 976, count: 2)
    card("▸  Zásoby podle expirace", 48, 998, 1024, 65)
}
render("suroviny", 880) {
    header("Suroviny"); text("Katalog surovin", 48, 124, 40, bold: true)
    text("Přehled surovin podle kategorií a jejich měrných jednotek.", 48, 181, 16)
    card("", 48, 226, 1024, 324)
    field("Otevřený seznam", 72, 250, 976, select: true)
    for x: CGFloat in [72, 568] {
        placeholder(x, 343, 190, 24); placeholder(x, 380, 456, 37)
        placeholder(x, 441, 190, 24); placeholder(x, 478, 456, 37)
    }
    card("▾  Přidat surovinu do seznamu", 48, 566, 504, 283)
    field("Název suroviny", 72, 626, 220)
    field("Kategorie", 308, 626, 220, select: true)
    field("Jednotka", 72, 706, 150, select: true)
    field("Minimální zásoba", 238, 706, 150)
    button("Uložit surovinu", 72, 793, 180, primary: true)
    card("▸  Vytvořit kategorii", 568, 566, 504, 65)
}
render("recepty", 1160) {
    header("Recepty"); text("Recepty", 48, 124, 40, bold: true)
    card("Uložené recepty", 48, 195, 504, 925)
    field("Detail receptu", 72, 255, 456, select: true)
    placeholder(72, 343, 456, 86)
    rows(72, 453, 456, count: 4)
    card("Nový recept", 568, 195, 504, 925)
    field("Název", 592, 255, 220)
    field("Počet porcí podle receptu", 828, 255, 220)
    field("Postup", 592, 343, 456, height: 88)
    box(592, 484, 456, 536, radius: 10)
    text("Suroviny pro uvedený počet porcí", 604, 494, 15, bold: true)
    field("Surovina", 610, 539, 420)
    field("Kategorie", 610, 622, 202, select: true)
    field("Jednotka", 828, 622, 202, select: true)
    field("Množství", 610, 705, 202)
    button("Odebrat surovinu", 610, 792, 195)
    button("Přidat surovinu", 610, 940, 182)
    button("Uložit recept", 592, 1050, 180, primary: true)
}
render("planovani", 1150) {
    header("Plánování"); text("Plánování jídel", 48, 124, 40, bold: true)
    card("Nový denní plán", 48, 195, 504, 495)
    field("Datum plánu", 72, 255, 456)
    box(72, 343, 456, 249, radius: 10)
    text("Jídla a porce", 86, 351, 15, bold: true)
    field("Recept · dostupné porce", 90, 389, 420, select: true)
    field("Plánovaný počet porcí", 90, 471, 200)
    button("Odebrat jídlo", 306, 495, 204)
    button("Přidat jídlo", 90, 545, 150)
    button("Uložit denní plán", 72, 621, 210, primary: true)
    card("Dostupné porce podle receptu", 568, 195, 504, 495)
    placeholder(592, 255, 160, 30)
    rows(592, 309, 456, count: 6)
    card("Moje plány / Všechny plány", 48, 706, 504, 412)
    field("Den plánu", 72, 766, 456, select: true)
    placeholder(72, 852, 456, 35)
    rows(72, 903, 456, count: 2)
    placeholder(72, 1000, 456, 32)
    button("Potvrdit přípravu a odepsat zásoby", 72, 1054, 456, primary: true)
    card("Nákupní seznam pro vybraný plán", 568, 706, 504, 412)
    rows(592, 766, 456, count: 5)
}
