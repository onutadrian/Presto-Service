export interface ICategory {
  id: number;
  name: string;
  selected?: boolean;
  removable?: boolean;
  category?: string | null;
}

export interface ICategoryTranslation {
  id: number;
  name: {
    en: string;
    ro: string;
    tr: string;
  }
}
