#version 120

uniform sampler2D texture;
uniform sampler2D lightmap;
uniform vec4 entityColor;
uniform int fogMode;

varying vec2 texcoord;
varying vec2 lmcoord;
varying vec4 color;

/* DRAWBUFFERS:02 */

void main() {
  vec4 c = texture2D(texture, texcoord) * color * texture2D(lightmap, lmcoord);
  c.rgb = mix(c.rgb, entityColor.rgb, entityColor.a);

  float fog = 1.0;

  if(fogMode == 9729) {
    fog = (gl_Fog.end - gl_FogFragCoord) * gl_Fog.scale;
  } else if(fogMode == 2048) {
    fog = exp(-gl_Fog.density * gl_FogFragCoord);
  }

  fog = clamp(fog, 0.0, 1.0);
  c.rgb = mix(gl_Fog.color.rgb, c.rgb, fog);

  gl_FragData[0] = c;
  gl_FragData[1] = vec4(1.0, 0.0, 0.0, c.a);
}