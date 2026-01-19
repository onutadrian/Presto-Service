export interface IStats {
  resolved: number;
  previousResolved: number;
  resolvedPercent: number | null;
  late: number;
  previousLate: number;
  latePercent: number | null;
  inProgress: number;
  previousInProgress: number;
  inProgressPercent: number | null;
  waiting: number;
  previousWaiting: number;
  waitingPercent: number | null;
}

export interface ICardStats {
  statusText: string;
  status: string;
  value: number;
  previous: number;
  percentage: number | null;
}

export class Stats implements IStats {
  resolved: number = 0;
  previousResolved: number = 0;
  resolvedPercent: number | null = 0;
  late: number = 0;
  previousLate: number = 0;
  latePercent: number | null = 0;
  inProgress: number = 0;
  previousInProgress: number = 0;
  inProgressPercent: number | null = 0;
  waiting: number = 0;
  previousWaiting: number = 0;
  waitingPercent: number | null = 0;

  constructor(dto?: any) {
    if (dto) {
      this.setValues(dto);
    }
  }

  private setValues(dto: IStats): void {
    this.resolved = dto.resolved ?? 0;
    this.previousResolved = dto.previousResolved ?? 0;
    this.resolvedPercent = dto.resolvedPercent !== null ? dto.resolvedPercent : null
    this.late = dto.late ?? 0;
    this.previousLate = dto.previousLate ?? 0;
    this.latePercent = dto.latePercent !== null ? dto.latePercent : null
    this.inProgress = dto.inProgress ?? 0;
    this.previousInProgress = dto.previousInProgress ?? 0;
    this.inProgressPercent = dto.inProgressPercent !== null ? dto.inProgressPercent : null
    this.waiting = dto.waiting ?? 0;
    this.previousWaiting = dto.previousWaiting ?? 0;
    this.waitingPercent = dto.waitingPercent !== null ? dto.waitingPercent : null;
  }

  getResolvedStats(): ICardStats {
    return {
      statusText: 'commons.labels.resolved',
      status: 'resoved',
      value: this.resolved,
      previous: this.previousResolved,
      percentage: this.resolvedPercent,
    };
  }

  getLateStats(): ICardStats {
    return {
      statusText: 'commons.labels.late',
      status: 'late',
      value: this.late,
      previous: this.previousLate,
      percentage: this.latePercent,
    };
  }

  getInProgressStats(): ICardStats {
    return {
      statusText: 'commons.labels.in_progress',
      status: 'in_progress',
      value: this.inProgress,
      previous: this.previousInProgress,
      percentage: this.inProgressPercent,
    };
  }

  getWaitingStats(): ICardStats {
    return {
      statusText: 'commons.labels.waiting',
      status: 'waiting',
      value: this.waiting,
      previous: this.previousWaiting,
      percentage: this.waitingPercent,
    };
  }

  getAllStats(): Array<ICardStats> {
    return [this.getResolvedStats(), this.getLateStats(), this.getInProgressStats(), this.getWaitingStats()]
  }
}
