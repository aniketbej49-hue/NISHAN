import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MonacoEditorModule } from 'ngx-monaco-editor-v2';
import { EditorApiService } from './services/editor-api.service';
import {
  ExecutionResult,
  Language,
  Problem,
  SubmissionSummary
} from './models/editor.models';

declare const monaco: any;

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule, MonacoEditorModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {
  languages: Language[] = [];
  problems: Problem[] = [];
  practiceHistory: SubmissionSummary[] = [];

  mode: 'PRACTICE' | 'PROBLEM' = 'PRACTICE';
  lastAction: 'RUN' | 'SUBMIT' = 'RUN';
  uiTheme: 'dark' | 'light' = 'dark';
  selectedLanguage: Language | null = null;
  selectedProblem: Problem | null = null;

  practiceTitle = '';
  sourceCode = '';
  customInput = '';

  private practiceCode = '';
  private problemCode = '';
  private practiceInput = '';
  private problemInput = '';

  isRunning = false;
  result: ExecutionResult | null = null;
  errorMessage = '';

  editorOptions: any = {
    theme: 'vs-dark',
    language: 'python',
    automaticLayout: true,
    fontSize: 15,
    minimap: { enabled: false },
    autoClosingBrackets: 'always',
    autoClosingQuotes: 'always',
    quickSuggestions: true,
    suggestOnTriggerCharacters: true
  };

  private snippetsRegistered = false;

  constructor(private api: EditorApiService) {}

  ngOnInit(): void {
    this.loadLanguages();
    this.loadProblems();
    this.loadPracticeHistory();
  }

  toggleTheme(): void {
    this.uiTheme = this.uiTheme === 'dark' ? 'light' : 'dark';
    this.editorOptions = {
      ...this.editorOptions,
      theme: this.uiTheme === 'dark' ? 'vs-dark' : 'vs'
    };
  }

  loadLanguages(): void {
    this.api.getLanguages().subscribe({
      next: (langs) => {
        this.languages = langs;
        if (langs.length > 0) {
          this.onLanguageChange(langs[0]);
        }
      },
      error: () => {
        this.errorMessage = 'Could not load languages. Make sure Spring Boot is running on port 8080.';
      }
    });
  }

  loadProblems(): void {
    this.api.getProblems().subscribe({
      next: (probs) => {
        this.problems = probs;
        if (probs.length > 0) {
          this.selectedProblem = probs[0];
          this.problemInput = probs[0].sampleInput || '';
        }
      }
    });
  }

  loadPracticeHistory(): void {
    this.api.getPracticeHistory().subscribe({
      next: (items) => (this.practiceHistory = items)
    });
  }

  onSourceCodeChange(code: string): void {
    this.sourceCode = code;
    if (this.mode === 'PRACTICE') {
      this.practiceCode = code;
    } else {
      this.problemCode = code;
    }
  }

  onLanguageChange(lang: Language): void {
    this.selectedLanguage = lang;
    const starter = lang.boilerplateCode || '';
    this.practiceCode = starter;
    this.problemCode = starter;
    this.sourceCode = starter;
    this.editorOptions = {
      ...this.editorOptions,
      language: this.mapToMonacoLanguage(lang.name)
    };
  }

  switchMode(newMode: 'PRACTICE' | 'PROBLEM'): void {
    if (this.mode === newMode) return;

    if (this.mode === 'PRACTICE') {
      this.practiceCode = this.sourceCode;
      this.practiceInput = this.customInput;
    } else {
      this.problemCode = this.sourceCode;
      this.problemInput = this.customInput;
    }

    this.mode = newMode;
    this.result = null;
    this.errorMessage = '';

    const starter = this.selectedLanguage?.boilerplateCode || '';
    if (newMode === 'PROBLEM') {
      this.sourceCode = this.problemCode || starter;
      this.problemCode = this.sourceCode;
      this.customInput = this.problemInput || (this.selectedProblem?.sampleInput || '');
    } else {
      this.sourceCode = this.practiceCode || starter;
      this.practiceCode = this.sourceCode;
      this.customInput = this.practiceInput;
    }
  }

  onProblemChange(problem: Problem): void {
    this.selectedProblem = problem;
    this.problemInput = problem.sampleInput || '';
    this.customInput = this.problemInput;
    this.problemCode = this.selectedLanguage?.boilerplateCode || '';
    this.sourceCode = this.problemCode;
    this.result = null;
  }

  loadSavedSnippet(item: SubmissionSummary): void {
    this.mode = 'PRACTICE';
    this.practiceTitle = item.problemTitle;
    this.sourceCode = item.sourceCode;
    this.practiceCode = item.sourceCode;
    this.customInput = item.customInput || '';
    this.practiceInput = this.customInput;
    const matchedLang = this.languages.find((l) => l.name === item.languageName);
    if (matchedLang) {
      this.selectedLanguage = matchedLang;
      this.editorOptions = {
        ...this.editorOptions,
        language: this.mapToMonacoLanguage(matchedLang.name)
      };
    }
  }

  runCode(): void {
    if (!this.selectedLanguage || !this.sourceCode.trim()) return;
    this.lastAction = 'RUN';
    this.isRunning = true;
    this.errorMessage = '';
    this.result = null;

    this.api.runCode({
      languageId: this.selectedLanguage.id,
      problemId: this.mode === 'PROBLEM' && this.selectedProblem ? this.selectedProblem.id : null,
      title: this.mode === 'PRACTICE' ? this.practiceTitle : undefined,
      sourceCode: this.sourceCode,
      stdin: this.customInput
    }).subscribe({
      next: (res) => {
        this.result = res;
        this.isRunning = false;
        if (this.mode === 'PRACTICE') {
          this.loadPracticeHistory();
        }
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Execution failed.';
        this.isRunning = false;
      }
    });
  }

  submitCode(): void {
    if (!this.selectedLanguage || !this.selectedProblem || !this.sourceCode.trim()) return;
    this.lastAction = 'SUBMIT';
    this.isRunning = true;
    this.errorMessage = '';
    this.result = null;

    this.api.submitCode({
      languageId: this.selectedLanguage.id,
      problemId: this.selectedProblem.id,
      sourceCode: this.sourceCode,
      stdin: ''
    }).subscribe({
      next: (res) => {
        this.result = res;
        this.isRunning = false;
      },
      error: (err) => {
        this.errorMessage = err?.error?.message || 'Submission failed.';
        this.isRunning = false;
      }
    });
  }

  onEditorInit(): void {
    if (this.snippetsRegistered || typeof monaco === 'undefined') return;
    this.snippetsRegistered = true;

    const snippets: Record<string, { label: string; insertText: string; detail: string }[]> = {
      java: [
        {
          label: 'psvm',
          insertText: 'public static void main(String[] args) {\n\t${1}\n}',
          detail: 'Main method'
        },
        {
          label: 'sout',
          insertText: 'System.out.println(${1});',
          detail: 'Print line to console'
        },
        {
          label: 'fori',
          insertText: 'for (int ${1:i} = 0; ${1:i} < ${2:n}; ${1:i}++) {\n\t${3}\n}',
          detail: 'Indexed for-loop'
        }
      ],
      python: [
        {
          label: 'defmain',
          insertText: 'def solve():\n\t${1:pass}\n\nif __name__ == "__main__":\n\tsolve()',
          detail: 'Main solver entry point'
        },
        {
          label: 'intinput',
          insertText: 'list(map(int, input().split()))',
          detail: 'Read space-separated integers'
        }
      ],
      cpp: [
        {
          label: 'cppmain',
          insertText: '#include <iostream>\nusing namespace std;\n\nint main() {\n\t${1}\n\treturn 0;\n}',
          detail: 'C++ main template'
        }
      ],
      c: [
        {
          label: 'cmain',
          insertText: '#include <stdio.h>\n\nint main(void) {\n\t${1}\n\treturn 0;\n}',
          detail: 'C main template'
        },
        {
          label: 'prf',
          insertText: 'printf("${1}\\n"${2});',
          detail: 'Print formatted output'
        }
      ]
    };

    Object.entries(snippets).forEach(([lang, items]) => {
      monaco.languages.registerCompletionItemProvider(lang, {
        provideCompletionItems: () => ({
          suggestions: items.map((s) => ({
            label: s.label,
            kind: monaco.languages.CompletionItemKind.Snippet,
            insertText: s.insertText,
            insertTextRules: monaco.languages.CompletionItemInsertTextRule.InsertAsSnippet,
            documentation: s.detail
          }))
        })
      });
    });
  }

  get consoleDisplay(): string {
    if (!this.result) return '';
    if (this.result.compileOutput) return this.result.compileOutput;
    if (this.result.stderr) return this.result.stderr;
    return this.result.stdout || '(No output)';
  }

  private mapToMonacoLanguage(name: string): string {
    const lower = name.toLowerCase();
    if (lower.includes('java') && !lower.includes('script')) return 'java';
    if (lower.includes('python')) return 'python';
    if (lower.includes('c++') || lower.includes('cpp')) return 'cpp';
    if (lower === 'c' || lower.startsWith('c ') || lower.startsWith('c(')) return 'c';
    if (lower.includes('javascript')) return 'javascript';
    return 'plaintext';
  }
}