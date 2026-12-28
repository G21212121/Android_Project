package com.boulderingapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.boulderingapp.data.local.entity.BoulderRouteEntity
import com.boulderingapp.data.local.entity.ExerciseEntity
import com.boulderingapp.data.local.entity.ExerciseSeriesEntity
import com.boulderingapp.data.local.entity.HangboardExerciseEntity
import com.boulderingapp.data.local.entity.RouteMediaEntity
import com.boulderingapp.data.local.entity.RouteTagEntity
import com.boulderingapp.data.local.entity.TrainingSectionEntity

@Dao
interface TrainingContentDao {

    @Query("DELETE FROM training_sections WHERE sessionId = :sessionId")
    suspend fun deleteSectionsBySessionId(sessionId: String)

    @Query("DELETE FROM training_sections WHERE planId = :planId")
    suspend fun deleteSectionsByPlanId(planId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSections(sections: List<TrainingSectionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutes(routes: List<BoulderRouteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRouteTags(tags: List<RouteTagEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRouteMedia(media: List<RouteMediaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<ExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHangboardExercises(exercises: List<HangboardExerciseEntity>)

    @Query("SELECT EXISTS(SELECT 1 FROM route_media WHERE uri = :uri)")
    suspend fun mediaUriExists(uri: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeries(series: List<ExerciseSeriesEntity>)
}
