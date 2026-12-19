import { ClassSubjectTemplate } from '../types/academy';

export interface CurriculumSubjectSeed {
  subjectName: string;
  maxMarks: number;
  isCompulsory: boolean;
  courseCode?: string;
}

export const ALL_CLASSES: string[] = [
  'Nursery',
  'Prep',
  'Class 1',
  'Class 2',
  'Class 3',
  'Class 4',
  'Class 5',
  'Class 6',
  'Class 7',
  'Class 8',
  'Class 9',
  'Class 10',
  'Class 11',
  'Class 12',
  'AIOU Matric',
  'AIOU FA / I.Com',
  'AIOU BA / ADP',
  'BA / B.Sc',
  'BS (4-Year)',
];

export const STUDY_GROUPS: string[] = [
  'General',
  'Science',
  'Arts / Humanities',
  'Pre-Medical',
  'Pre-Engineering',
  'ICS',
  'AIOU / Semester',
  'Custom',
];

export function suggestedGroupsForClass(className: string): string[] {
  switch (className) {
    case 'Nursery':
    case 'Prep':
    case 'Class 1':
    case 'Class 2':
    case 'Class 3':
    case 'Class 4':
    case 'Class 5':
    case 'Class 6':
    case 'Class 7':
    case 'Class 8':
      return ['General', 'Custom'];
    case 'Class 9':
    case 'Class 10':
      return ['Science', 'Arts / Humanities', 'Custom'];
    case 'Class 11':
    case 'Class 12':
      return ['Pre-Medical', 'Pre-Engineering', 'ICS', 'Arts / Humanities', 'Custom'];
    case 'AIOU Matric':
    case 'AIOU FA / I.Com':
    case 'AIOU BA / ADP':
    case 'BA / B.Sc':
    case 'BS (4-Year)':
      return ['AIOU / Semester', 'Arts / Humanities', 'Science', 'Custom'];
    default:
      return STUDY_GROUPS;
  }
}

export function defaultSubjectsFor(className: string, studyGroup: string): CurriculumSubjectSeed[] {
  const c = className.trim();
  const g = studyGroup.trim().toLowerCase();

  if (c === 'Nursery' || c === 'Prep') {
    return [
      { subjectName: 'English', maxMarks: 50, isCompulsory: true },
      { subjectName: 'Urdu', maxMarks: 50, isCompulsory: true },
      { subjectName: 'Mathematics', maxMarks: 50, isCompulsory: true },
      { subjectName: 'General Knowledge / Nazra', maxMarks: 50, isCompulsory: true },
      { subjectName: 'Drawing & Coloring', maxMarks: 25, isCompulsory: false },
    ];
  }

  if (c === 'Class 1' || c === 'Class 2' || c === 'Class 3') {
    return [
      { subjectName: 'English', maxMarks: 100, isCompulsory: true },
      { subjectName: 'Urdu', maxMarks: 100, isCompulsory: true },
      { subjectName: 'Mathematics', maxMarks: 100, isCompulsory: true },
      { subjectName: 'General Knowledge', maxMarks: 50, isCompulsory: true },
      { subjectName: 'Islamiat', maxMarks: 50, isCompulsory: true },
    ];
  }

  if (c === 'Class 4' || c === 'Class 5') {
    return [
      { subjectName: 'English', maxMarks: 100, isCompulsory: true },
      { subjectName: 'Urdu', maxMarks: 100, isCompulsory: true },
      { subjectName: 'Mathematics', maxMarks: 100, isCompulsory: true },
      { subjectName: 'General Science', maxMarks: 100, isCompulsory: true },
      { subjectName: 'Social Studies', maxMarks: 50, isCompulsory: true },
      { subjectName: 'Islamiat', maxMarks: 50, isCompulsory: true },
    ];
  }

  if (c === 'Class 6' || c === 'Class 7' || c === 'Class 8') {
    return [
      { subjectName: 'English', maxMarks: 100, isCompulsory: true },
      { subjectName: 'Urdu', maxMarks: 100, isCompulsory: true },
      { subjectName: 'Mathematics', maxMarks: 100, isCompulsory: true },
      { subjectName: 'General Science', maxMarks: 100, isCompulsory: true },
      { subjectName: 'History & Geography', maxMarks: 100, isCompulsory: true },
      { subjectName: 'Islamiat', maxMarks: 100, isCompulsory: true },
      { subjectName: 'Computer Education', maxMarks: 100, isCompulsory: false },
    ];
  }

  if (c === 'Class 9' || c === 'Class 10' || c.includes('9') || c.includes('10')) {
    const common: CurriculumSubjectSeed[] = [
      { subjectName: 'English', maxMarks: 75, isCompulsory: true },
      { subjectName: 'Urdu', maxMarks: 75, isCompulsory: true },
      { subjectName: 'Mathematics', maxMarks: 75, isCompulsory: true },
      { subjectName: 'Islamiat', maxMarks: 50, isCompulsory: true },
      { subjectName: 'Pakistan Studies', maxMarks: 50, isCompulsory: true },
      { subjectName: 'Tarjuma-tul-Quran', maxMarks: 50, isCompulsory: true },
    ];
    if (g.includes('arts')) {
      return [
        ...common,
        { subjectName: 'General Science', maxMarks: 75, isCompulsory: true },
        { subjectName: 'General Mathematics', maxMarks: 75, isCompulsory: true },
        { subjectName: 'Civics', maxMarks: 75, isCompulsory: false },
        { subjectName: 'Education', maxMarks: 75, isCompulsory: false },
      ];
    }
    return [
      ...common,
      { subjectName: 'Physics', maxMarks: 75, isCompulsory: true },
      { subjectName: 'Chemistry', maxMarks: 75, isCompulsory: true },
      { subjectName: 'Biology / Computer Science', maxMarks: 75, isCompulsory: true },
    ];
  }

  if (c === 'Class 11' || c === 'Class 12' || c.includes('11') || c.includes('12')) {
    const islamicOrPak: CurriculumSubjectSeed = c.includes('12')
      ? { subjectName: 'Pakistan Studies', maxMarks: 50, isCompulsory: true }
      : { subjectName: 'Islamiat Compulsory', maxMarks: 50, isCompulsory: true };
    const common: CurriculumSubjectSeed[] = [
      { subjectName: 'English', maxMarks: 100, isCompulsory: true },
      { subjectName: 'Urdu', maxMarks: 100, isCompulsory: true },
      islamicOrPak,
      { subjectName: 'Tarjuma-tul-Quran', maxMarks: 50, isCompulsory: true },
    ];
    if (g.includes('pre-medical')) {
      return [
        ...common,
        { subjectName: 'Biology', maxMarks: 85, isCompulsory: true },
        { subjectName: 'Physics', maxMarks: 85, isCompulsory: true },
        { subjectName: 'Chemistry', maxMarks: 85, isCompulsory: true },
      ];
    }
    if (g.includes('pre-engineering')) {
      return [
        ...common,
        { subjectName: 'Mathematics', maxMarks: 100, isCompulsory: true },
        { subjectName: 'Physics', maxMarks: 85, isCompulsory: true },
        { subjectName: 'Chemistry', maxMarks: 85, isCompulsory: true },
      ];
    }
    if (g.includes('ics')) {
      return [
        ...common,
        { subjectName: 'Mathematics', maxMarks: 100, isCompulsory: true },
        { subjectName: 'Computer Science', maxMarks: 75, isCompulsory: true },
        { subjectName: 'Physics / Statistics / Economics', maxMarks: 85, isCompulsory: true },
      ];
    }
    return [
      ...common,
      { subjectName: 'Civics', maxMarks: 100, isCompulsory: true },
      { subjectName: 'Education', maxMarks: 100, isCompulsory: true },
      { subjectName: 'Islamic Studies (Elective)', maxMarks: 100, isCompulsory: false },
    ];
  }

  if (c === 'AIOU Matric') {
    return [
      { subjectName: 'Functional English', maxMarks: 100, isCompulsory: true, courseCode: '207' },
      { subjectName: 'Urdu', maxMarks: 100, isCompulsory: true, courseCode: '204' },
      { subjectName: 'Islamiat Compulsory', maxMarks: 100, isCompulsory: true, courseCode: '201' },
      { subjectName: 'Pakistan Studies', maxMarks: 100, isCompulsory: true, courseCode: '202' },
      { subjectName: 'General Science', maxMarks: 100, isCompulsory: true, courseCode: '203' },
      { subjectName: 'General Mathematics', maxMarks: 100, isCompulsory: true, courseCode: '247' },
    ];
  }

  if (c === 'AIOU FA / I.Com') {
    return [
      { subjectName: 'Compulsory English I', maxMarks: 100, isCompulsory: true, courseCode: '386' },
      { subjectName: 'Compulsory English II', maxMarks: 100, isCompulsory: true, courseCode: '387' },
      { subjectName: 'Urdu Compulsory', maxMarks: 100, isCompulsory: true, courseCode: '363' },
      { subjectName: 'Islamiat Compulsory', maxMarks: 100, isCompulsory: true, courseCode: '316' },
      { subjectName: 'Pakistan Studies', maxMarks: 100, isCompulsory: true, courseCode: '317' },
      { subjectName: 'Principles of Accounting / Civics', maxMarks: 100, isCompulsory: false, courseCode: '311' },
    ];
  }

  if (c === 'AIOU BA / ADP' || c === 'BA / B.Sc' || c === 'BS (4-Year)') {
    return [
      { subjectName: 'Compulsory English I', maxMarks: 100, isCompulsory: true, courseCode: '1423' },
      { subjectName: 'Compulsory English II', maxMarks: 100, isCompulsory: true, courseCode: '1424' },
      { subjectName: 'Islamiat Compulsory', maxMarks: 100, isCompulsory: true, courseCode: '416' },
      { subjectName: 'Pakistan Studies', maxMarks: 100, isCompulsory: true, courseCode: '417' },
      { subjectName: 'ICT / Computer Basics', maxMarks: 100, isCompulsory: false, courseCode: '1431' },
      { subjectName: 'Education / Sociology / Elective', maxMarks: 100, isCompulsory: false, courseCode: '419' },
    ];
  }

  return [
    { subjectName: 'English', maxMarks: 100, isCompulsory: true },
    { subjectName: 'Urdu', maxMarks: 100, isCompulsory: true },
    { subjectName: 'Mathematics', maxMarks: 100, isCompulsory: true },
    { subjectName: 'Science', maxMarks: 100, isCompulsory: true },
  ];
}

export function buildAllPunjabTemplates(academyId: number, startId = 1): ClassSubjectTemplate[] {
  const list: ClassSubjectTemplate[] = [];
  let nextId = startId;
  ALL_CLASSES.forEach((cls) => {
    suggestedGroupsForClass(cls)
      .filter((g) => g !== 'Custom')
      .forEach((grp) => {
        defaultSubjectsFor(cls, grp).forEach((seed) => {
          list.push({
            id: nextId++,
            academyId,
            className: cls,
            studyGroup: grp,
            subjectName: seed.subjectName,
            maxMarks: seed.maxMarks,
            isCompulsory: seed.isCompulsory,
            courseCode: seed.courseCode ?? '',
          });
        });
      });
  });
  return list;
}
