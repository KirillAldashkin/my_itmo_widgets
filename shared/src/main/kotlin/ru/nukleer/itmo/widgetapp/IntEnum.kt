/*
Copyright (C) 2026  Kirill Aldashkin

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU General Public License for more details.

You should have received a copy of the GNU General Public License
along with this program.  If not, see <https://www.gnu.org/licenses/>.
*/

package ru.nukleer.itmo.widgetapp

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

interface IntEnum {
    val code: Int
}

open class IntEnumSerializer<T>(name: String, private val entries: List<T>) :
    KSerializer<T> where T : Enum<T>, T : IntEnum {

    override val descriptor = PrimitiveSerialDescriptor(name, PrimitiveKind.INT)
    override fun serialize(encoder: Encoder, value: T) = encoder.encodeInt(value.code)
    override fun deserialize(decoder: Decoder) = decoder.decodeInt().let { raw -> entries.first { it.code == raw } }
}
