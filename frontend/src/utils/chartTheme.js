// 获取图表主题配置
export function getChartTheme() {
  const style = getComputedStyle(document.documentElement);

  const getColor = (name) => {
    return style.getPropertyValue(`--md-sys-color-${name}`).trim();
  };

  return {
    primary: getColor("primary"),
    secondary: getColor("secondary"),
    tertiary: getColor("tertiary"),

    surface: getColor("surface"),
    onSurface: getColor("on-surface"),
    onSurfaceVariant: getColor("on-surface-variant"),

    outline: getColor("outline"),
    outlineVariant: getColor("outline-variant"),

    error: getColor("error"),

    fontFamily: style.getPropertyValue("--md-sys-typescale-font-family").trim(),

    animation: !window.matchMedia("(prefers-reduced-motion: reduce)").matches,
  };
}
