export const BELT_GRADES = [
    "KYU_10", "KYU_9", "KYU_8", "KYU_7", "KYU_6", "KYU_5", "KYU_4", "KYU_3", "KYU_2", "KYU_1",
    "DAN_1", "DAN_2", "DAN_3", "DAN_4", "DAN_5", "DAN_6", "DAN_7", "DAN_8", "DAN_9", "DAN_10"];
// KYU_5 -> "5. Kyu", DAN_1 -> "1. Dan"
export function formatBelt(beltGrade) {
    const [type, number] = beltGrade.split("_");

    return number + ". " + (type === "KYU" ? "Kyu" : "Dan");
}

// KYU_5 -> "belt--purple", DAN_1 -> "belt--dan" (klasserne findes i app.css)
export function getBeltColor(beltGrade) {
    if (beltGrade.startsWith("DAN_")) {
        return "belt--dan";
    }

    const colors = {
        KYU_10: "belt--white",
        KYU_9: "belt--yellow",
        KYU_8: "belt--orange",
        KYU_7: "belt--green",
        KYU_6: "belt--green",
        KYU_5: "belt--purple",
        KYU_4: "belt--purple",
        KYU_3: "belt--brown",
        KYU_2: "belt--brown",
        KYU_1: "belt--brown"
    };

    return colors[beltGrade] ?? "belt--white";
}

export function nextBelt(beltGrade) {
    const index = BELT_GRADES.indexOf(beltGrade);
    const nextGrade = BELT_GRADES[index + 1];
    return nextGrade;
}