export interface IDatatable<T>{
  totalItems: number;
  totalPages: number;
  currentPage: number;
  results: T[]
}
