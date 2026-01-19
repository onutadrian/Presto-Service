import { HttpParams } from '@angular/common/http';

export function toHttpParams(obj: object | any): HttpParams {
  let params = new HttpParams();
  for (const key in obj) {
    if (!obj.hasOwnProperty(key)) {
      continue;
    }
    const val = obj[key];
    if (val !== null && val !== undefined && val !== '') {
      params = params.append(key, val.toString());
    }
  }
  return params;
}
