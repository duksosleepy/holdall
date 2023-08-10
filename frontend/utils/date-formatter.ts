import {format} from "date-fns";

export class DateFormatter {
  public static MONTHS = [
    'January',
    'February',
    'March',
    'April',
    'May',
    'June',
    'July',
    'August',
    'September',
    'October',
    'November',
    'December',
  ];

  public static SHORT_MONTHS = [
    'Jan',
    'Feb',
    'March',
    'April',
    'May',
    'June',
    'July',
    'Aug',
    'Sept',
    'Oct',
    'Nov',
    'Dec',
  ];

  public static formatUsingDateFns(date: Date) {
    return format(date, 'dd MMM yyyy');
  }

  public static formatDate(date: Date): string {
    if (!date) {
      return '';
    }

    return date.getDate() + '/' + (date.getMonth() < 10 ? '0' : '') + (date.getMonth() + 1) + '/' + date.getFullYear();
  }

  public static formatTime(date: Date): string {
    if (!date) {
      return '';
    }

    return date.getHours() + ':' + date.getMinutes();
  }

  public static convertTZ(date: any) {
    return new Date(
      (typeof date === 'string' ? new Date(date) : date).toLocaleString('en-US', { timeZone: 'Asia/Calcutta' })
    );
  }

  public static formatDateFromStr(datestr: string, shortMoth: boolean = true): string {
    if (!datestr) {
      return '';
    }

    let date = new Date(datestr.toUpperCase().split('T')[0]);

    return (
      (date.getDate() < 10 ? '0' + date.getDate() : date.getDate()) +
      '-' +
      (shortMoth ? this.SHORT_MONTHS[date.getMonth()] : this.MONTHS[date.getMonth()]) +
      '-' +
      date.getFullYear()
    );
  }

  public static getDateFromStr(datestr: string): Date | undefined {
    if (!datestr || datestr.length <= 0) {
      return undefined;
    }

    return new Date(datestr.toUpperCase());
  }

  public static getDateFromStrNoTime(datestr: string): Date | any {
    if (!datestr) {
      return null;
    }

    return new Date(datestr.toUpperCase().split('T')[0]);
  }

  public static formatTimeFromStr(datestr: string): string {
    if (!datestr) {
      return '';
    }

    let date = new Date(datestr);
    var hours = date.getHours();
    var minutes = date.getMinutes();

    // Check whether AM or PM
    var newformat = hours >= 12 ? 'PM' : 'AM';

    // Find current hour in AM-PM Format
    hours = hours % 12;

    // To display "0" as "12"
    hours = hours ? hours : 12;
    minutes = minutes < 10 ? 0 + minutes : minutes;

    return hours + ':' + minutes + ' ' + newformat;
  }
}
