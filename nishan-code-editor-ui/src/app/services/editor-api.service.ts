import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  CodeRunRequest,
  ExecutionResult,
  Language,
  Problem,
  SubmissionSummary
} from '../models/editor.models';

@Injectable({
  providedIn: 'root'
})
export class EditorApiService {
  private readonly baseUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  getLanguages(): Observable<Language[]> {
    return this.http.get<Language[]>(`${this.baseUrl}/languages`);
  }

  getProblems(): Observable<Problem[]> {
    return this.http.get<Problem[]>(`${this.baseUrl}/problems`);
  }

  runCode(payload: CodeRunRequest): Observable<ExecutionResult> {
    return this.http.post<ExecutionResult>(`${this.baseUrl}/code/run`, payload);
  }

  submitCode(payload: CodeRunRequest): Observable<ExecutionResult> {
    return this.http.post<ExecutionResult>(`${this.baseUrl}/code/submit`, payload);
  }

  getPracticeHistory(): Observable<SubmissionSummary[]> {
    return this.http.get<SubmissionSummary[]>(`${this.baseUrl}/code/history/practice`);
  }
}
