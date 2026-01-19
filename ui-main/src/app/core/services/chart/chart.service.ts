import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})

export class ChartService {
  constructor() {
  }

  getChartOptions(): any {
    const documentStyle = getComputedStyle(document.documentElement);
    const textColor = documentStyle.getPropertyValue('--text-color');
    const textColorSecondary = documentStyle.getPropertyValue('--text-color-secondary');
    const surfaceBorder = documentStyle.getPropertyValue('--surface-border');
    return {
      animation: {
        duration: 0
      },
      maintainAspectRatio: false,
      aspectRatio: 0.6,
      plugins: {
        legend: {
          position: 'bottom',
          labels: {
            color: textColor
          }
        }
      },
      scales: {
        x: {
          ticks: {
            color: textColorSecondary,
          },
          grid: {
            color: 'white',
            drawBorder: false
          }
        },
        y: {
          ticks: {
            stepSize: 5,
            color: textColorSecondary
          },
          grid: {
            color: surfaceBorder,
            drawBorder: false
          },
          max: 15
        }

      }
    };
  }
}
