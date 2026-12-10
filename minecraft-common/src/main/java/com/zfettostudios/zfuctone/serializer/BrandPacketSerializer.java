package com.zfettostudios.zfuctone.serializer;

import lombok.experimental.UtilityClass;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

import java.nio.charset.StandardCharsets;

@UtilityClass
public class BrandPacketSerializer {
    public byte[] serialize(String string) {
        ByteBuf buf = Unpooled.buffer();
        try {
            writeString(buf, string);

            byte[] result = new byte[buf.readableBytes()];
            buf.readBytes(result);

            return result;
        } finally {
            buf.release();
        }
    }

    private void writeString(ByteBuf buf, String data) {
        byte[] bytes = data.getBytes(StandardCharsets.UTF_8);

        writeVarInt(buf, bytes.length);
        buf.writeBytes(bytes);
    }

    private void writeVarInt(ByteBuf buf, int value) {
        while ((value & ~0x7F) != 0) {
            buf.writeByte((value & 0x7F) | 0x80);
            value >>>= 7;
        }

        buf.writeByte(value);
    }
}
