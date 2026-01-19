export interface IPagination {
  size?: number;
  totalItems: number;
  totalPages: number;
  currentPage: number;
}

export class Pagination implements IPagination {
  // The number of elements in the page
  size = 15;
  // The total number of elements
  totalItems = 0;
  // The total number of pages
  totalPages = 0;
  // The current page number
  currentPage = 0;

  constructor(dto?: IPagination) {
    if (!dto) {
      return;
    }
    this.size = dto.size ? dto.size : this.size;
    this.totalItems = dto.totalItems;
    this.totalPages = dto.totalPages;
    this.currentPage = dto.currentPage;
  }
}
