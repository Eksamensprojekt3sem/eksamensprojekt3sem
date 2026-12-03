import {renderTeamDetail} from "./team-detail.js";

export function TeamPreviewPage() {
    const team = {
        id: 1,
        name: "Børnehold 8–12",
        description: "Børn fra 8 til 12 år",
        members: [
            {id: 1, firstName: "Emil", lastName: "Holm", age: 9, beltGrade: "KYU_7"},
            {id: 2, firstName: "Oskar", lastName: "Pedersen", age: 10, beltGrade: "KYU_9"},
            {id: 3, firstName: "Noah", lastName: "Bak", age: 11, beltGrade: "KYU_6"},
            {id: 4, firstName: "Freja", lastName: "Sand", age: 9, beltGrade: "KYU_8"},
            {id: 5, firstName: "Mikkel", lastName: "Krogh", age: 12, beltGrade: "KYU_5"}
        ],
        instructors: [
            {id: 10, firstName: "Jonas", lastName: "Berg"},
            {id: 11, firstName: "Maja", lastName: "Friis"}
        ]
    };

    const unassigned = [
        {id: 6, firstName: "Alma", lastName: "Larsen", age: 8},
        {id: 7, firstName: "Viktor", lastName: "Rask", age: 12},
        {id: 8, firstName: "Clara", lastName: "Poulsen", age: 10}
    ];
    const candidates = [
        {id: 3, firstName: "Peter", lastName: "Lund"},
        {id: 4, firstName: "Anna", lastName: "Vester"}
    ];

    return renderTeamDetail(team, unassigned, candidates, true);   // sidste værdi: true = admin, false = instruktør
}