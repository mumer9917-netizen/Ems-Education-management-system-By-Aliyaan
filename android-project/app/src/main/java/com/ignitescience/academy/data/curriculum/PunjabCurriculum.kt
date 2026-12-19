package com.ignitescience.academy.data.curriculum

import com.ignitescience.academy.data.entity.ClassSubjectTemplateEntity

data class CurriculumSubjectSeed(
    val subjectName: String,
    val maxMarks: Double,
    val isCompulsory: Boolean,
    val courseCode: String = ""
)

object PunjabCurriculum {
    val allClasses: List<String> = listOf(
        "Nursery",
        "Prep",
        "Class 1",
        "Class 2",
        "Class 3",
        "Class 4",
        "Class 5",
        "Class 6",
        "Class 7",
        "Class 8",
        "Class 9",
        "Class 10",
        "Class 11",
        "Class 12"
    )

    val higherEdAndAiouClasses: List<String> = listOf(
        "AIOU Matric",
        "AIOU FA / I.Com",
        "AIOU BA / ADP",
        "BA / B.Sc",
        "BS (4-Year)"
    )

    val allSupportedClasses: List<String> = allClasses + higherEdAndAiouClasses

    val studyGroups: List<String> = listOf(
        "General",
        "Science",
        "Arts / Humanities",
        "Pre-Medical",
        "Pre-Engineering",
        "ICS",
        "AIOU / Semester",
        "Custom"
    )

    fun suggestedGroupsForClass(className: String): List<String> = when (className) {
        "Nursery", "Prep", "Class 1", "Class 2", "Class 3", "Class 4", "Class 5",
        "Class 6", "Class 7", "Class 8" -> listOf("General", "Custom")
        "Class 9", "Class 10" -> listOf("Science", "Arts / Humanities", "Custom")
        "Class 11", "Class 12" -> listOf("Pre-Medical", "Pre-Engineering", "ICS", "Arts / Humanities", "Custom")
        "AIOU Matric", "AIOU FA / I.Com", "AIOU BA / ADP", "BA / B.Sc", "BS (4-Year)" ->
            listOf("AIOU / Semester", "Arts / Humanities", "Science", "Custom")
        else -> studyGroups
    }

    fun defaultSubjectsFor(className: String, studyGroup: String): List<CurriculumSubjectSeed> {
        val c = className.trim()
        val g = studyGroup.trim()

        if (c == "Nursery" || c == "Prep") {
            return listOf(
                CurriculumSubjectSeed("English", 50.0, true),
                CurriculumSubjectSeed("Urdu", 50.0, true),
                CurriculumSubjectSeed("Mathematics", 50.0, true),
                CurriculumSubjectSeed("General Knowledge / Nazra", 50.0, true),
                CurriculumSubjectSeed("Drawing & Coloring", 25.0, false)
            )
        }

        if (c in listOf("Class 1", "Class 2", "Class 3")) {
            return listOf(
                CurriculumSubjectSeed("English", 100.0, true),
                CurriculumSubjectSeed("Urdu", 100.0, true),
                CurriculumSubjectSeed("Mathematics", 100.0, true),
                CurriculumSubjectSeed("General Knowledge", 50.0, true),
                CurriculumSubjectSeed("Islamiat", 50.0, true)
            )
        }

        if (c in listOf("Class 4", "Class 5")) {
            return listOf(
                CurriculumSubjectSeed("English", 100.0, true),
                CurriculumSubjectSeed("Urdu", 100.0, true),
                CurriculumSubjectSeed("Mathematics", 100.0, true),
                CurriculumSubjectSeed("General Science", 100.0, true),
                CurriculumSubjectSeed("Social Studies", 50.0, true),
                CurriculumSubjectSeed("Islamiat", 50.0, true)
            )
        }

        if (c in listOf("Class 6", "Class 7", "Class 8")) {
            return listOf(
                CurriculumSubjectSeed("English", 100.0, true),
                CurriculumSubjectSeed("Urdu", 100.0, true),
                CurriculumSubjectSeed("Mathematics", 100.0, true),
                CurriculumSubjectSeed("General Science", 100.0, true),
                CurriculumSubjectSeed("History & Geography", 100.0, true),
                CurriculumSubjectSeed("Islamiat", 100.0, true),
                CurriculumSubjectSeed("Computer Education", 100.0, false)
            )
        }

        if (c == "AIOU Matric") {
            return listOf(
                CurriculumSubjectSeed("Functional English", 100.0, true, "207"),
                CurriculumSubjectSeed("Urdu", 100.0, true, "204"),
                CurriculumSubjectSeed("Islamiat Compulsory", 100.0, true, "201"),
                CurriculumSubjectSeed("Pakistan Studies", 100.0, true, "202"),
                CurriculumSubjectSeed("General Science", 100.0, true, "203"),
                CurriculumSubjectSeed("General Mathematics", 100.0, true, "247")
            )
        }

        if (c == "AIOU FA / I.Com") {
            return listOf(
                CurriculumSubjectSeed("Compulsory English-I", 100.0, true, "386"),
                CurriculumSubjectSeed("Compulsory English-II", 100.0, true, "387"),
                CurriculumSubjectSeed("Urdu", 100.0, true, "363"),
                CurriculumSubjectSeed("Islamiat Compulsory", 100.0, true, "316"),
                CurriculumSubjectSeed("Pakistan Studies", 100.0, true, "317"),
                CurriculumSubjectSeed("Principles of Accounting", 100.0, false, "311")
            )
        }

        if (c == "AIOU BA / ADP" || c == "BA / B.Sc") {
            return listOf(
                CurriculumSubjectSeed("Compulsory English-I", 100.0, true, "1423"),
                CurriculumSubjectSeed("Compulsory English-II", 100.0, true, "1424"),
                CurriculumSubjectSeed("Pakistan Studies", 100.0, true, "417"),
                CurriculumSubjectSeed("Islamic Studies", 100.0, true, "416"),
                CurriculumSubjectSeed("Basics of ICT", 100.0, false, "1431"),
                CurriculumSubjectSeed("Principles of Economics", 100.0, false, "402")
            )
        }

        if (c == "BS (4-Year)") {
            return listOf(
                CurriculumSubjectSeed("Functional English", 100.0, true, "ENG-101"),
                CurriculumSubjectSeed("Quantitative Reasoning", 100.0, true, "MTH-101"),
                CurriculumSubjectSeed("Introduction to Computing", 100.0, true, "CS-101"),
                CurriculumSubjectSeed("Islamic Studies", 100.0, true, "ISL-101"),
                CurriculumSubjectSeed("Pakistan Studies", 100.0, true, "PAK-101")
            )
        }

        if (c == "Class 9" || c == "Class 10" || c.contains("9") || c.contains("10")) {
            val common = listOf(
                CurriculumSubjectSeed("English", 75.0, true),
                CurriculumSubjectSeed("Urdu", 75.0, true),
                CurriculumSubjectSeed("Mathematics", 75.0, true),
                CurriculumSubjectSeed("Islamiat", 50.0, true),
                CurriculumSubjectSeed("Pakistan Studies", 50.0, true),
                CurriculumSubjectSeed("Tarjuma-tul-Quran", 50.0, true)
            )
            return when {
                g.contains("Arts", ignoreCase = true) -> common + listOf(
                    CurriculumSubjectSeed("General Science", 75.0, true),
                    CurriculumSubjectSeed("General Mathematics", 75.0, true),
                    CurriculumSubjectSeed("Civics", 75.0, false),
                    CurriculumSubjectSeed("Education", 75.0, false)
                )
                else -> common + listOf(
                    CurriculumSubjectSeed("Physics", 75.0, true),
                    CurriculumSubjectSeed("Chemistry", 75.0, true),
                    CurriculumSubjectSeed("Biology / Computer Science", 75.0, true)
                )
            }
        }

        if (c == "Class 11" || c == "Class 12" || c.contains("11") || c.contains("12")) {
            val islamicOrPak = if (c.contains("12")) {
                CurriculumSubjectSeed("Pakistan Studies", 50.0, true)
            } else {
                CurriculumSubjectSeed("Islamiat Compulsory", 50.0, true)
            }
            val common = listOf(
                CurriculumSubjectSeed("English", 100.0, true),
                CurriculumSubjectSeed("Urdu", 100.0, true),
                islamicOrPak,
                CurriculumSubjectSeed("Tarjuma-tul-Quran", 50.0, true)
            )
            return when {
                g.contains("Pre-Medical", ignoreCase = true) -> common + listOf(
                    CurriculumSubjectSeed("Biology", 85.0, true),
                    CurriculumSubjectSeed("Physics", 85.0, true),
                    CurriculumSubjectSeed("Chemistry", 85.0, true)
                )
                g.contains("Pre-Engineering", ignoreCase = true) -> common + listOf(
                    CurriculumSubjectSeed("Mathematics", 100.0, true),
                    CurriculumSubjectSeed("Physics", 85.0, true),
                    CurriculumSubjectSeed("Chemistry", 85.0, true)
                )
                g.contains("ICS", ignoreCase = true) -> common + listOf(
                    CurriculumSubjectSeed("Mathematics", 100.0, true),
                    CurriculumSubjectSeed("Computer Science", 75.0, true),
                    CurriculumSubjectSeed("Physics / Statistics / Economics", 85.0, true)
                )
                else -> common + listOf(
                    CurriculumSubjectSeed("Civics", 100.0, true),
                    CurriculumSubjectSeed("Education", 100.0, true),
                    CurriculumSubjectSeed("Islamic Studies (Elective)", 100.0, false)
                )
            }
        }

        return listOf(
            CurriculumSubjectSeed("English", 100.0, true),
            CurriculumSubjectSeed("Urdu", 100.0, true),
            CurriculumSubjectSeed("Mathematics", 100.0, true),
            CurriculumSubjectSeed("Science", 100.0, true)
        )
    }

    fun buildAllPunjabTemplates(academyId: Long): List<ClassSubjectTemplateEntity> = buildList {
        allClasses.forEach { cls ->
            suggestedGroupsForClass(cls).filter { it != "Custom" }.forEach { grp ->
                defaultSubjectsFor(cls, grp).forEach { seed ->
                    add(
                        ClassSubjectTemplateEntity(
                            academyId = academyId,
                            className = cls,
                            studyGroup = grp,
                            subjectName = seed.subjectName,
                            maxMarks = seed.maxMarks,
                            isCompulsory = seed.isCompulsory,
                            courseCode = seed.courseCode
                        )
                    )
                }
            }
        }
    }
}
