package io.github.alexcorrea2001lemon.sycee.di

import android.content.Context
import androidx.room.Room
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.alexcorrea2001lemon.sycee.data.db.ClaveDb
import io.github.alexcorrea2001lemon.sycee.data.db.SyceeDb
import io.github.alexcorrea2001lemon.sycee.domain.reloj.Reloj
import io.github.alexcorrea2001lemon.sycee.domain.reloj.RelojSistema
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DbModule {
    @Provides
    @Singleton
    fun db(@ApplicationContext context: Context): SyceeDb {
        System.loadLibrary("sqlcipher")
        val fabrica = SupportOpenHelperFactory(ClaveDb.obtener(context))
        return Room.databaseBuilder(context, SyceeDb::class.java, "sycee.db")
            .openHelperFactory(fabrica)
            .addMigrations(*SyceeDb.MIGRACIONES)
            .build()
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RelojModule {
    @Binds abstract fun reloj(r: RelojSistema): Reloj
}
