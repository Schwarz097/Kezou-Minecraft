package com.schwarz097.kezoumod.data;

import com.schwarz097.kezoumod.config.KezouConfig;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.schwarz097.kezoumod.model.CongenitalTrigram;
import com.schwarz097.kezoumod.model.Divination;
import com.schwarz097.kezoumod.model.Hex;


public record CompassState(
        int upper,
        int lower,
        int movingLine,
        long castDayTime,
        long castGameTime
) {
    public static final Codec<CompassState> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.intRange(1, 8).fieldOf("upper").forGetter(CompassState::upper),
                    Codec.intRange(1, 8).fieldOf("lower").forGetter(CompassState::lower),
                    Codec.intRange(1, 6).fieldOf("moving_line").forGetter(CompassState::movingLine),
                    Codec.LONG.fieldOf("cast_day_time").forGetter(CompassState::castDayTime),
                    Codec.LONG.fieldOf("cast_game_time").forGetter(CompassState::castGameTime)
            ).apply(instance, CompassState::new));

    public CompassState {
        if (upper < 1 || upper > 8 || lower < 1 || lower > 8
                || movingLine < 1 || movingLine > 6) {
            throw new IllegalArgumentException("Invalid compass state");
        }
    }

    public static CompassState fromDivination(
            Divination divination, long dayTime, long gameTime) {
        return new CompassState(
                divination.getOriginal().getUpper().getOrder(),
                divination.getOriginal().getLower().getOrder(),
                divination.getMovingLine(),
                dayTime,
                gameTime
        );
    }

    public Divination toDivination() {
        return new Divination(
                new Hex(
                        CongenitalTrigram.fromOrder(upper),
                        CongenitalTrigram.fromOrder(lower)
                ),
                movingLine
        );
    }

    public long effectRemainingTicks(long currentGameTime) {
        long duration = 20L * KezouConfig.value(KezouConfig.CAST_DURATION_SECONDS);
        if (currentGameTime < castGameTime || castGameTime < 0) return 0;
        return Math.max(0L, duration - (currentGameTime - castGameTime));
    }

}
