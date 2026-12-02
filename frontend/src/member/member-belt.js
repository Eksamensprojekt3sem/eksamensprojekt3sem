export function formatBelt(beltGrade) {
    const [type, number] = beltGrade.split("_");

    return number + ". " + (type === "KYU" ? "Kyu" : "Dan");
}

export function getBeltColor(beltGrade) {
    if (beltGrade.startsWith("DAN_")) {
        return "belt--dan";
    }

    const colors = {
        KYU_10: "belt--white",
        KYU_9: "belt--yellow",
        KYU_8: "belt--yellow",
        KYU_7: "belt--orange",
        KYU_6: "belt--green",
        KYU_5: "belt--green",
        KYU_4: "belt--purple",
        KYU_3: "belt--purple",
        KYU_2: "belt--brown",
        KYU_1: "belt--brown"
    };

    return colors[beltGrade] ?? "belt--white";
}