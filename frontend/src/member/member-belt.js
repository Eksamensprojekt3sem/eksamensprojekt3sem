// KYU_5 -> "5. Kyu", DAN_1 -> "1. Dan"
export function formatBelt(beltGrade) {
    const [type, number] = beltGrade.split("_");
    return number + ". " + (type === "KYU" ? "Kyu" : "Dan");
}

// KYU_10 -> "white", KYU_5 -> "purple", DAN_1 -> "dan" (klassen hedder belt--<farve> i app.css)
export function beltColor(beltGrade) {
    const [type, number] = beltGrade.split("_");
    const kyu = Number(number);

    if (type === "DAN") {
        return "dan";
    }
    if (kyu === 10) {
        return "white";
    }
    if (kyu === 9) {
        return "yellow";
    }
    if (kyu === 8) {
        return "orange";
    }
    if (kyu >= 6) {
        return "green";
    }
    if (kyu >= 4) {
        return "purple";
    }
    return "brown";
}

