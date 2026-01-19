import { Pipe, PipeTransform } from '@angular/core';

@Pipe({
  name: 'productivityPipe',
  standalone: true
})
export class ProductivityPipe implements PipeTransform {

  transform(values: number[], ...args: unknown[]): string[] {
    const totalSum = values.reduce((acc, num) => acc + num, 0);
    const widths: string[] = [];
    const maxClass = 12; // Maximum class number

    values.forEach(num => {
      const widthPercentage = (num / totalSum) * maxClass;
      const widthClass = `w-${Math.ceil(widthPercentage)}`;
      widths.push(widthClass);
    });

    return widths;
  }

}
