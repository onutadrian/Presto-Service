import { MissingTranslationHandler, MissingTranslationHandlerParams } from '@ngx-translate/core';

export class MentenoMissingTranslationHandler implements MissingTranslationHandler {
  handle(params: MissingTranslationHandlerParams): string {
    return `Translation is missing (${params.key})`;
  }
}
