package br.com.brasiltravel.brasiltravel.config;

import java.math.BigDecimal;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.MongoTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.bson.types.Decimal128;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

/**
 * Por padrao o Spring Data grava BigDecimal como texto. Aqui os valores monetarios passam a ser
 * gravados como Decimal128 (tipo numerico decimal exato do MongoDB), o que permite somar, comparar
 * e agregar precos diretamente no banco sem perda de precisao.
 */
@Configuration
@EnableTransactionManagement
public class MongoConfig {

    @Bean
    public MongoCustomConversions mongoCustomConversions() {
        return MongoCustomConversions.create(adapter -> {
            adapter.useNativeDriverJavaTimeCodecs(); // datas locais persistidas como UTC, sem depender do fuso da maquina
            adapter.registerConverter(new BigDecimalParaDecimal128());
            adapter.registerConverter(new Decimal128ParaBigDecimal());
        });
    }

    @Bean
    public MongoTransactionManager transactionManager(MongoDatabaseFactory factory) {
        return new MongoTransactionManager(factory);
    }

    @WritingConverter
    static class BigDecimalParaDecimal128 implements Converter<BigDecimal, Decimal128> {
        @Override
        public Decimal128 convert(BigDecimal origem) {
            return new Decimal128(origem);
        }
    }

    @ReadingConverter
    static class Decimal128ParaBigDecimal implements Converter<Decimal128, BigDecimal> {
        @Override
        public BigDecimal convert(Decimal128 origem) {
            return origem.bigDecimalValue();
        }
    }
}
