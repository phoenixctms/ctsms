package org.phoenixctms.ctsms.web.jersey;

import java.math.BigDecimal;
import java.util.Iterator;

import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverter;
import io.swagger.v3.core.converter.ModelConverterContext;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.media.ArraySchema;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.Schema;

/**
 * Swagger takes a byte[] for a base64 string, but Gson reads and writes it as an array of numbers (see GsonMessageBodyHandler).
 */
public class ByteArrayConverter implements ModelConverter {

	@Override
	public Schema resolve(AnnotatedType type, ModelConverterContext context, Iterator<ModelConverter> chain) {
		if (byte[].class.equals(Json.mapper().constructType(type.getType()).getRawClass())) {
			return new ArraySchema().items(new IntegerSchema().minimum(BigDecimal.valueOf(Byte.MIN_VALUE)).maximum(BigDecimal.valueOf(Byte.MAX_VALUE)));
		}
		return chain.hasNext() ? chain.next().resolve(type, context, chain) : null;
	}
}
