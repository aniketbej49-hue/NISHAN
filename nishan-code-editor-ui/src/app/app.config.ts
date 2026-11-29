import { ApplicationConfig, importProvidersFrom } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { MonacoEditorModule } from 'ngx-monaco-editor-v2';

import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient(),
    importProvidersFrom(
      MonacoEditorModule.forRoot({
        baseUrl: 'assets',
        defaultOptions: {
          scrollBeyondLastLine: false,
          automaticLayout: true,
          minimap: { enabled: false },
          fontSize: 15,
          autoClosingBrackets: 'always',
          autoClosingQuotes: 'always',
          quickSuggestions: true,
          suggestOnTriggerCharacters: true
        }
      })
    )
  ]
};