import { jsPDF } from 'jspdf';
import {
  AcademyProfile,
  AcademySettings,
  AttendanceRecord,
  EXAM_TYPE_LABELS,
  Exam,
  ExamMark,
  ExamSubject,
  FeePayment,
  Student,
  TimetableEntry,
} from '../types/academy';

function hexToRgb(hex: string | undefined, fallback: [number, number, number]): [number, number, number] {
  if (!hex) return fallback;
  const clean = hex.replace('#', '').trim();
  if (clean.length !== 6) return fallback;
  const r = parseInt(clean.slice(0, 2), 16);
  const g = parseInt(clean.slice(2, 4), 16);
  const b = parseInt(clean.slice(4, 6), 16);
  if (Number.isNaN(r) || Number.isNaN(g) || Number.isNaN(b)) return fallback;
  return [r, g, b];
}

function resolveBranding(settings: AcademySettings, academy?: AcademyProfile) {
  return {
    name: academy?.name || settings.academyName || 'EMS Education System',
    address: academy?.address || settings.academyAddress || '',
    contact: academy?.contactNumber || settings.academyContact || '',
    whatsapp: academy?.whatsappNumber || settings.whatsappNumber || settings.academyContact || '',
    headerNote: academy?.pdfHeaderNote ?? settings.pdfHeaderNote ?? 'Official Document',
    logoDataUrl: academy?.logoDataUrl || settings.logoDataUrl,
    primaryColor: academy?.primaryColor || settings.primaryColor || '#1D4ED8',
    secondaryColor: academy?.secondaryColor || settings.secondaryColor || '#6D28D9',
    currency: academy?.currency || settings.currency || 'PKR',
    passingPercentage: academy?.passingPercentage ?? settings.passingPercentage ?? 33,
    gradeAPlusThreshold: academy?.gradeAPlusThreshold ?? settings.gradeAPlusThreshold ?? 90,
    gradeAThreshold: academy?.gradeAThreshold ?? settings.gradeAThreshold ?? 80,
    gradeBThreshold: academy?.gradeBThreshold ?? settings.gradeBThreshold ?? 70,
    gradeCThreshold: academy?.gradeCThreshold ?? settings.gradeCThreshold ?? 60,
    gradeDThreshold: academy?.gradeDThreshold ?? settings.gradeDThreshold ?? 50,
  };
}

async function loadLogoDataUrl(customLogo?: string): Promise<string | null> {
  if (customLogo && customLogo.startsWith('data:image/')) {
    return customLogo;
  }
  try {
    if (typeof fetch === 'undefined') return null;
    const res = await fetch('/ems-logo.png');
    if (!res.ok) return null;
    const blob = await res.blob();
    return await new Promise<string>((resolve) => {
      const reader = new FileReader();
      reader.onloadend = () => resolve(reader.result as string);
      reader.readAsDataURL(blob);
    });
  } catch {
    return null;
  }
}

function imageFormatFromDataUrl(dataUrl: string): 'JPEG' | 'PNG' | 'WEBP' {
  if (dataUrl.startsWith('data:image/png')) return 'PNG';
  if (dataUrl.startsWith('data:image/webp')) return 'WEBP';
  return 'JPEG';
}

function hasArabicScript(text: string): boolean {
  return /[\u0600-\u06FF]/.test(text);
}

function fitText(doc: jsPDF, text: string, maxWidthPt: number): string {
  const clean = text.trim();
  if (!clean) return '';
  if (doc.getTextWidth(clean) <= maxWidthPt) return clean;
  let end = clean.length;
  while (end > 1 && doc.getTextWidth(`${clean.slice(0, end)}...`) > maxWidthPt) {
    end--;
  }
  return end <= 1 ? clean.slice(0, 1) : `${clean.slice(0, end).trimEnd()}...`;
}

export function drawTextSmart(
  doc: jsPDF,
  text: string,
  x: number,
  y: number,
  options?: { fontSize?: number; color?: string; bold?: boolean; maxWidth?: number }
) {
  if (!text) return;
  if (!hasArabicScript(text) || typeof document === 'undefined') {
    doc.text(text, x, y);
    return;
  }
  const fontSize = options?.fontSize ?? 11;
  const scale = 3;
  const canvas = document.createElement('canvas');
  const ctx = canvas.getContext('2d');
  if (!ctx) {
    doc.text(text, x, y);
    return;
  }
  const fontStr = `${options?.bold ? '700' : '400'} ${fontSize * scale}px "Noto Sans Arabic", "DM Sans", sans-serif`;
  ctx.font = fontStr;
  const widthPx = Math.ceil(ctx.measureText(text).width) + 16;
  const heightPx = Math.ceil(fontSize * scale * 1.6);
  canvas.width = Math.max(10, widthPx);
  canvas.height = Math.max(10, heightPx);
  ctx.font = fontStr;
  ctx.fillStyle = options?.color ?? '#0f172a';
  ctx.textBaseline = 'middle';
  ctx.direction = 'rtl';
  ctx.textAlign = 'right';
  ctx.fillText(text, canvas.width - 8, canvas.height / 2);
  const dataUrl = canvas.toDataURL('image/png');
  const ptWidth = Math.min(options?.maxWidth ?? 420, canvas.width / scale);
  const ptHeight = canvas.height / scale;
  doc.addImage(dataUrl, 'PNG', x, y - ptHeight * 0.72, ptWidth, ptHeight);
}

async function createBrandedDoc(
  settings: AcademySettings,
  title: string,
  subtitle: string,
  academy?: AcademyProfile
): Promise<{ doc: jsPDF; y: number; brand: ReturnType<typeof resolveBranding> }> {
  const doc = new jsPDF({ unit: 'pt', format: 'a4' });
  const brand = resolveBranding(settings, academy);
  const [pr, pg, pb] = hexToRgb(brand.primaryColor, [29, 78, 216]);

  doc.setFillColor(pr, pg, pb);
  doc.rect(0, 0, 595, 98, 'F');

  const logo = await loadLogoDataUrl(brand.logoDataUrl);
  if (logo) {
    doc.setFillColor(255, 255, 255);
    doc.roundedRect(36, 19, 54, 54, 8, 8, 'F');
    try {
      doc.addImage(logo, imageFormatFromDataUrl(logo), 40, 23, 46, 46);
    } catch {
      // Fallback cleanly if custom logo bytes fail decoding
    }
  }

  doc.setTextColor(255, 255, 255);
  doc.setFont('helvetica', 'bold');
  doc.setFontSize(17);
  drawTextSmart(doc, brand.name, 104, 34, { fontSize: 17, color: '#ffffff', bold: true });

  doc.setFont('helvetica', 'normal');
  doc.setFontSize(9);
  drawTextSmart(doc, `${brand.address}  •  Ph: ${brand.contact}  •  WA: ${brand.whatsapp}`, 104, 51, {
    fontSize: 9,
    color: '#e2e8f0',
  });
  drawTextSmart(doc, `${title}  |  ${subtitle}`, 104, 67, { fontSize: 9.5, color: '#ffffff', bold: true });
  if (brand.headerNote) {
    drawTextSmart(doc, brand.headerNote, 104, 83, { fontSize: 8.5, color: '#dbeafe' });
  }

  doc.setTextColor(100, 116, 139);
  doc.setFontSize(8.5);
  doc.text(`Generated: ${new Date().toISOString().replace('T', ' ').slice(0, 16)}`, 36, 118);
  doc.setDrawColor(226, 232, 240);
  doc.line(36, 126, 559, 126);

  return { doc, y: 146, brand };
}

function addFooter(doc: jsPDF, brand: ReturnType<typeof resolveBranding>, pageNumber = 1) {
  doc.setTextColor(148, 163, 184);
  doc.setFontSize(8.5);
  doc.text(`${brand.name} • ${brand.headerNote || 'Official Document'}`, 36, 816);
  doc.text(`Page ${pageNumber}`, 522, 816);
}

export function gradeForPercentage(
  pct: number,
  config?: Partial<
    Pick<
      AcademyProfile,
      'gradeAPlusThreshold' | 'gradeAThreshold' | 'gradeBThreshold' | 'gradeCThreshold' | 'gradeDThreshold'
    >
  >
): string {
  const aPlus = config?.gradeAPlusThreshold ?? 90;
  const a = config?.gradeAThreshold ?? 80;
  const b = config?.gradeBThreshold ?? 70;
  const c = config?.gradeCThreshold ?? 60;
  const d = config?.gradeDThreshold ?? 50;
  if (pct >= aPlus) return 'A+';
  if (pct >= a) return 'A';
  if (pct >= b) return 'B';
  if (pct >= c) return 'C';
  if (pct >= d) return 'D';
  return 'F';
}

export function isPassingPercentage(pct: number, passingPercentage = 33): boolean {
  return pct >= passingPercentage;
}

export async function downloadFeeReceiptPdf(
  settings: AcademySettings,
  student: Student,
  payment: FeePayment,
  academy?: AcademyProfile
) {
  const { doc, y: startY, brand } = await createBrandedDoc(
    settings,
    'Official Fee Receipt',
    `Receipt #${payment.receiptNumber}`,
    academy
  );
  let y = startY;
  const classDesc = [
    student.className,
    student.section ? `Sec ${student.section}` : '',
    student.studyGroup ? `(${student.studyGroup})` : '',
  ]
    .filter(Boolean)
    .join(' ');

  const rows: [string, string][] = [
    ['Receipt Number', payment.receiptNumber],
    ['Payment Date', payment.paymentDate],
    ['Fee Month', payment.feeMonth],
    ['Student ID', student.studentCode],
    ['Student Name', student.fullName],
    ['Father Name', student.fatherName],
    ['Class & Roll No', `${classDesc} — Roll #${student.rollNumber}`],
    ['Total Monthly Fee', `${brand.currency} ${payment.totalFee.toLocaleString()}`],
    ['Amount Paid', `${brand.currency} ${payment.amountPaid.toLocaleString()}`],
    ['Remaining Balance', `${brand.currency} ${payment.remainingBalance.toLocaleString()}`],
  ];

  rows.forEach(([k, v]) => {
    doc.setDrawColor(226, 232, 240);
    doc.rect(36, y - 14, 523, 24);
    doc.setFont('helvetica', 'normal');
    doc.setFontSize(10);
    doc.setTextColor(71, 85, 105);
    doc.text(k, 46, y + 2);
    doc.setFont('helvetica', 'bold');
    doc.setTextColor(15, 23, 42);
    drawTextSmart(doc, v, 230, y + 2, { fontSize: 10, bold: true });
    y += 24;
  });

  y += 28;
  doc.setFont('helvetica', 'normal');
  doc.setTextColor(71, 85, 105);
  doc.text('Authorized Signature: ________________________', 36, y);
  addFooter(doc, brand, 1);
  doc.save(`receipt_${payment.receiptNumber}.pdf`);
}

export async function downloadStudentListPdf(
  settings: AcademySettings,
  students: Student[],
  academy?: AcademyProfile
) {
  const { doc, y: startY, brand } = await createBrandedDoc(
    settings,
    'Student Directory',
    `Total: ${students.length}`,
    academy
  );
  const [pr, pg, pb] = hexToRgb(brand.primaryColor, [29, 78, 216]);
  let y = startY;
  let pageNum = 1;

  const drawCols = (yy: number) => {
    doc.setFont('helvetica', 'bold');
    doc.setFontSize(9.5);
    doc.setTextColor(pr, pg, pb);
    doc.text('ID', 36, yy);
    doc.text('Student Name', 115, yy);
    doc.text('Father Name', 235, yy);
    doc.text('Class / Group', 345, yy);
    doc.text('Roll', 440, yy);
    doc.text('Fee', 480, yy);
    doc.text('Status', 525, yy);
  };

  drawCols(y);
  y += 18;

  doc.setFont('helvetica', 'normal');
  doc.setTextColor(30, 41, 59);
  students.forEach((s) => {
    if (y > 780) {
      addFooter(doc, brand, pageNum);
      doc.addPage();
      pageNum++;
      y = 50;
      drawCols(y);
      y += 18;
      doc.setFont('helvetica', 'normal');
      doc.setTextColor(30, 41, 59);
    }
    doc.text(s.studentCode, 36, y);
    doc.text(s.fullName.slice(0, 19), 115, y);
    doc.text(s.fatherName.slice(0, 17), 235, y);
    doc.text(`${s.className}${s.section ? `-${s.section}` : ''}`.slice(0, 15), 345, y);
    doc.text(s.rollNumber, 440, y);
    doc.text(`${s.monthlyFee}`, 480, y);
    doc.text(s.isActive ? 'Active' : 'Inactive', 525, y);
    y += 17;
  });

  addFooter(doc, brand, pageNum);
  doc.save(`ems_students_${new Date().toISOString().slice(0, 10)}.pdf`);
}

export async function downloadStudentProfilePdf(
  settings: AcademySettings,
  student: Student,
  attendance: AttendanceRecord[],
  fees: FeePayment[],
  examSummaries: { title: string; obtained: number; total: number }[],
  strengths: string[] = [],
  weaknesses: string[] = [],
  academy?: AcademyProfile
) {
  const { doc, y: startY, brand } = await createBrandedDoc(
    settings,
    'Student Performance Report',
    `${student.fullName} (${student.studentCode})`,
    academy
  );
  let y = startY;

  if (student.photoDataUrl && student.photoDataUrl.startsWith('data:image/')) {
    try {
      doc.addImage(student.photoDataUrl, imageFormatFromDataUrl(student.photoDataUrl), 488, 138, 68, 68);
      doc.setDrawColor(203, 213, 225);
      doc.rect(488, 138, 68, 68);
    } catch {
      // Ignore invalid data url
    }
  }

  doc.setFont('helvetica', 'bold');
  doc.setFontSize(11);
  doc.setTextColor(15, 23, 42);
  doc.text('Personal & Academic Information', 36, y);
  y += 18;

  doc.setFont('helvetica', 'normal');
  doc.setFontSize(10);
  doc.setTextColor(51, 65, 85);
  doc.text(`Student Name: ${student.fullName}    |    Father Name: ${student.fatherName}`, 36, y);
  y += 16;
  doc.text(
    `Class: ${student.className}${student.section ? ` (${student.section})` : ''}    |    Group: ${student.studyGroup || 'General'}    |    Roll #: ${student.rollNumber}`,
    36,
    y
  );
  y += 16;
  doc.text(
    `Contact: ${student.contactNumber || '-'}    |    Parent Contact: ${student.parentContactNumber || '-'}`,
    36,
    y
  );
  y += 16;
  doc.text(
    `Monthly Fee: ${brand.currency} ${student.monthlyFee}    |    Admitted: ${student.admissionDate}`,
    36,
    y
  );
  y += 26;

  const present = attendance.filter((a) => a.status === 'PRESENT').length;
  const pct = attendance.length ? ((present / attendance.length) * 100).toFixed(1) : '0.0';
  doc.setFont('helvetica', 'bold');
  doc.setTextColor(15, 23, 42);
  doc.text('Attendance Summary', 36, y);
  y += 16;
  doc.setFont('helvetica', 'normal');
  doc.setTextColor(51, 65, 85);
  doc.text(`Marked Days: ${attendance.length}    |    Present: ${present}    |    Attendance: ${pct}%`, 36, y);
  y += 24;

  if (strengths.length > 0 || weaknesses.length > 0) {
    doc.setFont('helvetica', 'bold');
    doc.setTextColor(15, 23, 42);
    doc.text('Subject Strengths & Areas Needing Improvement', 36, y);
    y += 16;
    doc.setFont('helvetica', 'normal');
    doc.setTextColor(22, 163, 74);
    doc.text(`Strengths (>=75%): ${strengths.length ? strengths.join(', ') : 'None recorded yet'}`, 36, y);
    y += 15;
    doc.setTextColor(220, 38, 38);
    doc.text(`Focus Areas (<50%): ${weaknesses.length ? weaknesses.join(', ') : 'None identified'}`, 36, y);
    y += 24;
  }

  doc.setFont('helvetica', 'bold');
  doc.setTextColor(15, 23, 42);
  doc.text('Fee Payment History', 36, y);
  y += 16;
  doc.setFont('helvetica', 'normal');
  doc.setTextColor(51, 65, 85);
  fees.slice(0, 6).forEach((f) => {
    doc.text(
      `${f.feeMonth}  •  Paid: ${brand.currency} ${f.amountPaid}  •  Balance: ${f.remainingBalance}  •  #${f.receiptNumber}`,
      36,
      y
    );
    y += 15;
  });
  if (!fees.length) {
    doc.text('No fee payments recorded.', 36, y);
    y += 15;
  }

  y += 14;
  doc.setFont('helvetica', 'bold');
  doc.setTextColor(15, 23, 42);
  doc.text('Examination History', 36, y);
  y += 16;
  doc.setFont('helvetica', 'normal');
  doc.setTextColor(51, 65, 85);
  examSummaries.slice(0, 10).forEach((e) => {
    const p = e.total > 0 ? (e.obtained / e.total) * 100 : 0;
    const g = gradeForPercentage(p, brand);
    doc.text(`${e.title}: ${e.obtained} / ${e.total} (${p.toFixed(1)}% • Grade ${g})`, 36, y);
    y += 15;
  });
  if (!examSummaries.length) {
    doc.text('No examinations recorded.', 36, y);
  }

  addFooter(doc, brand, 1);
  doc.save(`performance_report_${student.studentCode}.pdf`);
}

export async function downloadAttendanceReportPdf(
  settings: AcademySettings,
  date: string,
  rows: { student: Student; status: string }[],
  academy?: AcademyProfile
) {
  const { doc, y: startY, brand } = await createBrandedDoc(settings, 'Attendance Report', `Date: ${date}`, academy);
  let y = startY;
  let pageNum = 1;
  doc.setFontSize(10);
  doc.setTextColor(30, 41, 59);
  rows.forEach((r) => {
    if (y > 780) {
      addFooter(doc, brand, pageNum);
      doc.addPage();
      pageNum++;
      y = 50;
    }
    doc.text(`${r.student.rollNumber}  •  ${r.student.fullName} (${r.student.className})`, 36, y);
    doc.text(r.status, 470, y);
    y += 17;
  });
  addFooter(doc, brand, pageNum);
  doc.save(`attendance_${date}.pdf`);
}

export async function downloadFeeSummaryPdf(
  settings: AcademySettings,
  title: string,
  month: string,
  lines: string[],
  academy?: AcademyProfile
) {
  const { doc, y: startY, brand } = await createBrandedDoc(settings, title, `Month: ${month}`, academy);
  let y = startY;
  let pageNum = 1;
  doc.setFontSize(9.5);
  doc.setTextColor(30, 41, 59);
  lines.forEach((line) => {
    if (y > 780) {
      addFooter(doc, brand, pageNum);
      doc.addPage();
      pageNum++;
      y = 50;
    }
    doc.text(line, 36, y);
    y += 17;
  });
  addFooter(doc, brand, pageNum);
  doc.save(`${title.toLowerCase().replace(/\s+/g, '_')}_${month}.pdf`);
}

export async function downloadExamReportPdf(
  settings: AcademySettings,
  exam: Exam,
  subjects: ExamSubject[],
  rankedRows: { student: Student; obtained: number; total: number; pct: number; rank: number }[],
  academy?: AcademyProfile
) {
  const examTypeLabel = exam.examType ? EXAM_TYPE_LABELS[exam.examType] : 'Examination';
  const { doc, y: startY, brand } = await createBrandedDoc(
    settings,
    'Class Examination Report',
    `${exam.title} (${examTypeLabel}) • ${exam.className}`,
    academy
  );
  const [pr, pg, pb] = hexToRgb(brand.primaryColor, [29, 78, 216]);
  let y = startY;
  let pageNum = 1;

  const drawCols = (yy: number) => {
    doc.setFillColor(pr, pg, pb);
    doc.rect(36, yy - 14, 523, 22, 'F');
    doc.setDrawColor(203, 213, 225);
    [76, 255, 375, 448, 500].forEach((x) => doc.line(x, yy - 14, x, yy + 8));
    doc.setFont('helvetica', 'bold');
    doc.setFontSize(9.5);
    doc.setTextColor(255, 255, 255);
    doc.text('Pos', 56, yy, { align: 'center' });
    doc.text('Student Name', 84, yy);
    doc.text('Obtained / Total', 315, yy, { align: 'center' });
    doc.text('Pct %', 411, yy, { align: 'center' });
    doc.text('Grade', 474, yy, { align: 'center' });
    doc.text('Status', 529, yy, { align: 'center' });
  };

  drawCols(y);
  y += 22;

  doc.setFont('helvetica', 'normal');
  doc.setFontSize(9.5);
  rankedRows.forEach((r) => {
    if (y > 770) {
      addFooter(doc, brand, pageNum);
      doc.addPage();
      pageNum++;
      y = 50;
      drawCols(y);
      y += 22;
      doc.setFont('helvetica', 'normal');
      doc.setFontSize(9.5);
    }
    const passed = isPassingPercentage(r.pct, brand.passingPercentage);
    doc.setDrawColor(203, 213, 225);
    doc.rect(36, y - 14, 523, 20);
    [76, 255, 375, 448, 500].forEach((x) => doc.line(x, y - 14, x, y + 6));
    doc.setTextColor(30, 41, 59);
    doc.text(`#${r.rank}`, 56, y, { align: 'center' });
    doc.text(fitText(doc, r.student.fullName, 165), 84, y);
    doc.text(`${r.obtained} / ${r.total}`, 315, y, { align: 'center' });
    doc.text(`${r.pct.toFixed(1)}%`, 411, y, { align: 'center' });
    doc.text(gradeForPercentage(r.pct, brand), 474, y, { align: 'center' });
    doc.setTextColor(passed ? 22 : 220, passed ? 163 : 38, passed ? 74 : 38);
    doc.setFont('helvetica', 'bold');
    doc.text(passed ? 'PASS' : 'FAIL', 529, y, { align: 'center' });
    doc.setFont('helvetica', 'normal');
    y += 20;
  });
  addFooter(doc, brand, pageNum);
  doc.save(`exam_${exam.title.replace(/\s+/g, '_')}_report.pdf`);
}

export async function buildIndividualResultCardDoc(
  settings: AcademySettings,
  exam: Exam,
  student: Student,
  subjects: ExamSubject[],
  marks: ExamMark[],
  rank: number,
  teacherRemarks = '',
  academy?: AcademyProfile
): Promise<{ doc: jsPDF; fileName: string; totalObt: number; totalMax: number; pct: number; grade: string; passed: boolean }> {
  const examTypeLabel = exam.examType ? EXAM_TYPE_LABELS[exam.examType] : 'Examination';
  const { doc, y: startY, brand } = await createBrandedDoc(
    settings,
    'Official Student Result Card',
    `${exam.title} (${examTypeLabel}) • ${exam.examDate}`,
    academy
  );
  const [pr, pg, pb] = hexToRgb(brand.primaryColor, [29, 78, 216]);
  const [sr, sg, sb] = hexToRgb(brand.secondaryColor, [109, 40, 217]);
  let y = startY;

  // Student Photograph Box
  doc.setDrawColor(203, 213, 225);
  doc.rect(488, 138, 70, 72);
  if (student.photoDataUrl && student.photoDataUrl.startsWith('data:image/')) {
    try {
      doc.addImage(student.photoDataUrl, imageFormatFromDataUrl(student.photoDataUrl), 489, 139, 68, 70);
    } catch {
      // Fallback initials
    }
  } else {
    const initials = student.fullName
      .split(' ')
      .filter(Boolean)
      .map((w) => w[0]?.toUpperCase() ?? '')
      .slice(0, 2)
      .join('');
    doc.setFont('helvetica', 'bold');
    doc.setFontSize(14);
    doc.setTextColor(100, 116, 139);
    doc.text(initials || 'ST', 513, 179);
  }

  doc.setFont('helvetica', 'bold');
  doc.setFontSize(11);
  doc.setTextColor(15, 23, 42);
  drawTextSmart(doc, `Student Name: ${student.fullName}`, 36, y, { fontSize: 11, bold: true });
  y += 17;
  doc.setFont('helvetica', 'normal');
  doc.setFontSize(10);
  doc.setTextColor(51, 65, 85);
  drawTextSmart(doc, `Father Name: ${student.fatherName}`, 36, y, { fontSize: 10 });
  y += 17;
  const clsSec = [
    student.className,
    student.section ? `Section ${student.section}` : '',
    student.studyGroup ? `(${student.studyGroup})` : '',
  ]
    .filter(Boolean)
    .join(' · ');
  doc.text(`Class & Section: ${clsSec}   |   Roll No: ${student.rollNumber}`, 36, y);
  y += 17;
  doc.text(`Student ID: ${student.studentCode}   |   Exam Date: ${exam.examDate}`, 36, y);
  y += 28;

  // Subject table with bounded 6-column grid: Subject | Total | Obtained | % | Grade | Status
  const colDividers = [244, 304, 372, 432, 488];
  const drawSubjectHeader = (yy: number) => {
    doc.setFillColor(pr, pg, pb);
    doc.rect(36, yy - 15, 523, 24, 'F');
    doc.setDrawColor(255, 255, 255);
    colDividers.forEach((x) => doc.line(x, yy - 15, x, yy + 9));
    doc.setFont('helvetica', 'bold');
    doc.setFontSize(9.5);
    doc.setTextColor(255, 255, 255);
    doc.text('Subject', 44, yy + 1);
    doc.text('Total', 274, yy + 1, { align: 'center' });
    doc.text('Obtained', 338, yy + 1, { align: 'center' });
    doc.text('%', 402, yy + 1, { align: 'center' });
    doc.text('Grade', 460, yy + 1, { align: 'center' });
    doc.text('Status', 523, yy + 1, { align: 'center' });
  };

  let pageNum = 1;
  drawSubjectHeader(y);
  y += 23;

  let totalMax = 0;
  let totalObt = 0;
  doc.setFont('helvetica', 'normal');
  doc.setFontSize(9.5);

  subjects.forEach((sub) => {
    if (y > 750) {
      addFooter(doc, brand, pageNum);
      doc.addPage();
      pageNum++;
      y = 54;
      drawSubjectHeader(y);
      y += 23;
      doc.setFont('helvetica', 'normal');
      doc.setFontSize(9.5);
    }

    const obt = marks.find((m) => m.subjectId === sub.id)?.obtainedMarks ?? 0;
    totalMax += sub.totalMarks;
    totalObt += obt;
    const subPct = sub.totalMarks > 0 ? (obt / sub.totalMarks) * 100 : 0;
    const subGrade = gradeForPercentage(subPct, brand);
    const subPass = isPassingPercentage(subPct, brand.passingPercentage);

    doc.setDrawColor(203, 213, 225);
    doc.rect(36, y - 14, 523, 22);
    colDividers.forEach((x) => doc.line(x, y - 14, x, y + 8));

    doc.setTextColor(30, 41, 59);
    const subjLabel = hasArabicScript(sub.subjectName) ? sub.subjectName : fitText(doc, sub.subjectName, 192);
    drawTextSmart(doc, subjLabel, 44, y + 1, { fontSize: 9.5, maxWidth: 192 });
    doc.text(`${sub.totalMarks}`, 274, y + 1, { align: 'center' });
    doc.text(Number.isInteger(obt) ? `${obt}` : obt.toFixed(1), 338, y + 1, { align: 'center' });
    doc.text(`${subPct.toFixed(1)}%`, 402, y + 1, { align: 'center' });
    doc.text(subGrade, 460, y + 1, { align: 'center' });
    doc.setTextColor(subPass ? 22 : 220, subPass ? 163 : 38, subPass ? 74 : 38);
    doc.setFont('helvetica', 'bold');
    doc.text(subPass ? 'PASS' : 'FAIL', 523, y + 1, { align: 'center' });
    doc.setFont('helvetica', 'normal');
    y += 22;
  });

  if (y > 600) {
    addFooter(doc, brand, pageNum);
    doc.addPage();
    pageNum++;
    y = 60;
  }

  const pct = totalMax > 0 ? (totalObt / totalMax) * 100 : 0;
  const grade = gradeForPercentage(pct, brand);
  const passed = isPassingPercentage(pct, brand.passingPercentage);

  y += 14;
  doc.setFillColor(241, 245, 249);
  doc.setDrawColor(203, 213, 225);
  doc.rect(36, y - 16, 523, 50, 'FD');

  doc.setFont('helvetica', 'bold');
  doc.setFontSize(10.5);
  doc.setTextColor(sr, sg, sb);
  doc.text(
    `Grand Total: ${totalObt.toFixed(1)} / ${totalMax}    |    Percentage: ${pct.toFixed(1)}%    |    Grade: ${grade}`,
    46,
    y + 1
  );
  doc.setTextColor(15, 23, 42);
  doc.text(
    `Class Position: #${rank}    |    Overall Result: ${passed ? 'PASSED' : 'NEEDS IMPROVEMENT (FAIL)'}`,
    46,
    y + 21
  );
  y += 62;

  doc.setFont('helvetica', 'bold');
  doc.setFontSize(10.5);
  doc.setTextColor(15, 23, 42);
  doc.text('Teacher Remarks:', 36, y);
  y += 16;

  const effectiveRemark =
    teacherRemarks.trim() ||
    (pct >= 85
      ? 'Outstanding academic performance. Keep up the dedication and excellence.'
      : pct >= 65
        ? 'Good progress. Consistent revision will help reach the top position.'
        : passed
          ? 'Satisfactory effort. Needs extra practice in weaker subjects.'
          : 'Requires focused attention, regular attendance, and remedial support.');

  doc.setDrawColor(203, 213, 225);
  doc.rect(36, y - 14, 523, 40);
  doc.setFont('helvetica', 'normal');
  doc.setFontSize(9.5);
  doc.setTextColor(51, 65, 85);
  const safeRemark = hasArabicScript(effectiveRemark) ? effectiveRemark : fitText(doc, effectiveRemark, 505);
  drawTextSmart(doc, safeRemark, 44, y + 6, { fontSize: 9.5, maxWidth: 505 });
  y += 80;

  doc.setDrawColor(148, 163, 184);
  doc.line(36, y, 206, y);
  doc.text('Class Teacher Signature', 121, y + 15, { align: 'center' });
  doc.line(389, y, 559, y);
  doc.text('Principal Signature', 474, y + 15, { align: 'center' });

  addFooter(doc, brand, pageNum);
  const fileName = `result_card_${student.studentCode}_${exam.id}.pdf`;
  return { doc, fileName, totalObt, totalMax, pct, grade, passed };
}

export async function downloadIndividualResultCardPdf(
  settings: AcademySettings,
  exam: Exam,
  student: Student,
  subjects: ExamSubject[],
  marks: ExamMark[],
  rank: number,
  teacherRemarks = '',
  academy?: AcademyProfile
) {
  const { doc, fileName } = await buildIndividualResultCardDoc(
    settings,
    exam,
    student,
    subjects,
    marks,
    rank,
    teacherRemarks,
    academy
  );
  doc.save(fileName);
}

export async function createIndividualResultCardBlob(
  settings: AcademySettings,
  exam: Exam,
  student: Student,
  subjects: ExamSubject[],
  marks: ExamMark[],
  rank: number,
  teacherRemarks = '',
  academy?: AcademyProfile
): Promise<{ blob: Blob; fileName: string; summaryText: string }> {
  const { doc, fileName, totalObt, totalMax, pct, grade, passed } = await buildIndividualResultCardDoc(
    settings,
    exam,
    student,
    subjects,
    marks,
    rank,
    teacherRemarks,
    academy
  );
  const blob = doc.output('blob');
  const academyName = academy?.name || settings.academyName;
  const summaryText = [
    `Assalam-o-Alaikum,`,
    `${academyName} — Official Result Card`,
    `Student: ${student.fullName} (Roll #${student.rollNumber}, ${student.className})`,
    `Examination: ${exam.title} (${exam.examDate})`,
    `Marks: ${totalObt.toFixed(1)} / ${totalMax} (${pct.toFixed(1)}%)`,
    `Grade: ${grade} | Position: #${rank} | Result: ${passed ? 'PASSED' : 'NEEDS IMPROVEMENT'}`,
  ].join('\n');
  return { blob, fileName, summaryText };
}

export async function downloadTimetablePdf(
  settings: AcademySettings,
  className: string,
  entries: TimetableEntry[],
  academy?: AcademyProfile
) {
  const { doc, y: startY, brand } = await createBrandedDoc(
    settings,
    'Weekly Class Timetable',
    `Class: ${className}`,
    academy
  );
  const [pr, pg, pb] = hexToRgb(brand.primaryColor, [29, 78, 216]);
  let y = startY;
  let pageNum = 1;
  doc.setFontSize(10);
  const days = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY'];
  days.forEach((day) => {
    const list = entries.filter((e) => e.dayOfWeek === day);
    if (!list.length) return;
    if (y > 760) {
      addFooter(doc, brand, pageNum);
      doc.addPage();
      pageNum++;
      y = 50;
    }
    doc.setFont('helvetica', 'bold');
    doc.setTextColor(pr, pg, pb);
    doc.text(day, 36, y);
    y += 16;
    doc.setFont('helvetica', 'normal');
    doc.setTextColor(30, 41, 59);
    list.forEach((e) => {
      if (y > 780) {
        addFooter(doc, brand, pageNum);
        doc.addPage();
        pageNum++;
        y = 50;
      }
      doc.text(
        `${e.startTime} - ${e.endTime}  |  ${e.className}  |  ${e.subjectName}  |  ${e.teacherName}`,
        48,
        y
      );
      y += 15;
    });
    y += 8;
  });
  addFooter(doc, brand, pageNum);
  doc.save(`timetable_${className.replace(/\s+/g, '_')}.pdf`);
}
