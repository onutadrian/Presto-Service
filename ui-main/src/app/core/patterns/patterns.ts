export class Patterns {
  public static readonly MIN_UPPER_MIN_LOWER = /^(?=.*?[A-Z])(?=.*?[a-z])/;
  public static readonly SPECIAL_CHARACTERS = /^(?=.*[0-9])(?=.*[("&!?*'$%:+,\-<=#.@;>\/)])/;
  public static readonly EMAIL = /^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;
  public static readonly LATIN_EXTENDED = /[A-Za-zĂăÂâČčÎîȘșşȚț ]*/;
}
