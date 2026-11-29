export interface Language {
  id: number;
  name: string;
  judge0Id: number;
  boilerplateCode: string;
}

export interface Problem {
  id: number;
  title: string;
  statement: string;
  difficulty: 'EASY' | 'MEDIUM' | 'HARD';
  sampleInput: string;
  sampleOutput: string;
  timeLimitMs: number;
  memoryLimitKb: number;
}

export interface CodeRunRequest {
  languageId: number;
  problemId: number | null;
  title?: string;
  sourceCode: string;
  stdin: string;
}

export interface ExecutionResult {
  submissionId: number;
  status: string;
  stdout: string | null;
  stderr: string | null;
  compileOutput: string | null;
  executionTimeMs: number | null;
  memoryUsedKb: number | null;
  passedTestCases: number | null;
  totalTestCases: number | null;
}

export interface SubmissionSummary {
  id: number;
  problemId: number | null;
  problemTitle: string;
  mode: 'PRACTICE' | 'PROBLEM';
  languageName: string;
  sourceCode: string;
  customInput: string | null;
  status: string;
  stdout: string | null;
  stderr: string | null;
  executionTimeMs: number | null;
  memoryUsedKb: number | null;
  submittedAt: string;
}