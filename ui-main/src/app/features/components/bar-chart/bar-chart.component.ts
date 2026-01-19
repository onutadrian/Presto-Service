import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';

import { ChartModule } from 'primeng/chart';
import { IBarChart, IDataset, BarChartDataset } from '@app/core/models/chart/chart.model';
import { ChartOptions } from 'chart.js';
import { ChartService } from '@app/core/services/chart/chart.service';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-bar-chart',
  standalone: true,
  imports: [ChartModule],
  templateUrl: './bar-chart.component.html',
  styleUrls: ['./bar-chart.component.scss']
})
export class BarChartComponent implements OnChanges {
  @Input() barChart: IBarChart | undefined;

  barChartData: any; //TODO add types here.
  barChartOptions: ChartOptions | undefined;

  constructor(
    private chartService: ChartService,
    private ts: TranslateService,
  ) {
  }

  ngOnChanges(changes: SimpleChanges) {
    const isInitialization = Object.keys(changes).some((key: string): boolean => changes[key].isFirstChange());
    if (isInitialization) {
      return;
    }
    this.initBarChart();
  }

  ngOnInit(): void {
    this.initBarChart()
  }

  private initBarChart(): void {
    const datasets = this.barChart?.barChartData.map((dataset: IDataset) => new BarChartDataset(this.ts, dataset))
    this.barChartData = {
      labels: this.barChart?.barChartLabels,
      datasets
    };
    this.barChartOptions = this.chartService.getChartOptions();
  }

}
