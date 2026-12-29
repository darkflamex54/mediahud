set -e
CP=$(gradle -q -I inspect.gradle printClasspath | sed -n 's/^CP://p' | paste -sd:)
JAR=$(echo "$CP" | tr : '\n' | grep -i minecraft | grep -E '\.jar$' | while read j; do unzip -l "$j" | grep -q 'net/minecraft/client/multiplayer/ClientLevel.class' && echo "$j" && break; done)
echo "JAR=$JAR"
unzip -l "$JAR" | grep -oE 'net/minecraft/[^ ]*(Clock|Weather|Timeline)[^ $]*\.class'
for c in $(unzip -l "$JAR" | grep -oE 'net/minecraft/[^ ]*(ClockManager|WeatherEffectRenderer|WorldClock)[^ $]*\.class' | sed 's/\.class//;s#/#.#g') net.minecraft.client.multiplayer.ClientLevel net.minecraft.world.level.Level; do
  echo "=== $c"
  javap -p -cp "$CP" $c | grep -iE 'class |interface |clock|time|rain|thunder|weather|tick'
done
echo "=== bytecode: who reads rain level"
javap -c -p -cp "$CP" net.minecraft.client.renderer.WeatherEffectRenderer | grep -E '^  [a-z].*\(|RainLevel|ThunderLevel|Precipitation' | head -40
