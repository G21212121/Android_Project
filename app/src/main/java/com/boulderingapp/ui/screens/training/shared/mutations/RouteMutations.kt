package com.boulderingapp.ui.screens.training.shared.mutations

import com.boulderingapp.domain.model.BoulderRoute
import com.boulderingapp.domain.model.MediaType
import com.boulderingapp.domain.model.TrainingMedia
import com.boulderingapp.domain.model.TrainingSection
import com.boulderingapp.domain.model.TrainingSession

// Czyste, niemutowalne operacje na trasach boulderowych w ramach TrainingSession

internal fun TrainingSession.findNewestRouteId(): String? = sections
    .filterIsInstance<TrainingSection.BoulderingSection>()
    .lastOrNull { it.routes.isNotEmpty() }
    ?.routes
    ?.lastOrNull()
    ?.id

internal fun TrainingSession.findRoute(
    sectionId: String,
    routeId: String
): BoulderRoute? = sections
    .filterIsInstance<TrainingSection.BoulderingSection>()
    .firstOrNull { it.id == sectionId }
    ?.routes
    ?.firstOrNull { it.id == routeId }

internal fun TrainingSession.refreshRouteCommitTimeIfNewest(
    routeId: String,
    nowElapsedSeconds: Long
): TrainingSession {
    if (findNewestRouteId() != routeId) return this
    return copy(
        sections = sections.map { section ->
            if (section is TrainingSection.BoulderingSection) {
                section.copy(
                    routes = section.routes.map { route ->
                        if (route.id == routeId) {
                            route.copy(loggedAtSeconds = nowElapsedSeconds)
                        } else {
                            route
                        }
                    }
                )
            } else {
                section
            }
        }
    )
}

internal fun TrainingSession.updateRoute(
    sectionId: String,
    routeId: String,
    nowElapsedSeconds: Long,
    transform: (BoulderRoute) -> BoulderRoute
): TrainingSession {
    val newestRouteId = findNewestRouteId()
    return copy(
        sections = sections.map { section ->
            if (section is TrainingSection.BoulderingSection && section.id == sectionId) {
                section.copy(
                    routes = section.routes.map { route ->
                        if (route.id == routeId) {
                            val updated = transform(route)
                            if (routeId == newestRouteId) {
                                updated.copy(loggedAtSeconds = nowElapsedSeconds)
                            } else {
                                updated
                            }
                        } else {
                            route
                        }
                    }
                )
            } else {
                section
            }
        }
    )
}

internal fun TrainingSession.addRoute(
    sectionId: String,
    route: BoulderRoute
): TrainingSession = copy(
    sections = sections.map { section ->
        if (section is TrainingSection.BoulderingSection && section.id == sectionId) {
            section.copy(routes = section.routes + route)
        } else {
            section
        }
    }
)

internal fun TrainingSession.deleteRoute(
    sectionId: String,
    routeId: String
): TrainingSession = copy(
    sections = sections.map { section ->
        if (section is TrainingSection.BoulderingSection && section.id == sectionId) {
            section.copy(routes = section.routes.filterNot { it.id == routeId })
        } else {
            section
        }
    }
)

internal fun TrainingSession.addRouteMedia(
    sectionId: String,
    routeId: String,
    media: TrainingMedia,
    nowElapsedSeconds: Long
): TrainingSession = addRouteMediaList(sectionId, routeId, listOf(media), nowElapsedSeconds)

internal fun TrainingSession.addRouteMediaList(
    sectionId: String,
    routeId: String,
    mediaItems: List<TrainingMedia>,
    nowElapsedSeconds: Long
): TrainingSession {
    if (mediaItems.isEmpty()) return this
    return updateRoute(sectionId, routeId, nowElapsedSeconds) { route ->
        val remainingImages = (BoulderRoute.MAX_IMAGES - route.media.count { it.type == MediaType.IMAGE })
            .coerceAtLeast(0)
        val remainingVideos = (BoulderRoute.MAX_VIDEOS - route.media.count { it.type == MediaType.VIDEO })
            .coerceAtLeast(0)

        val acceptedImages = mediaItems
            .filter { it.type == MediaType.IMAGE }
            .take(remainingImages)
        val acceptedVideos = mediaItems
            .filter { it.type == MediaType.VIDEO }
            .take(remainingVideos)

        val toAppend = acceptedImages + acceptedVideos
        if (toAppend.isEmpty()) route else route.copy(media = route.media + toAppend)
    }
}

internal fun TrainingSession.removeRouteMedia(
    sectionId: String,
    routeId: String,
    mediaId: String,
    nowElapsedSeconds: Long
): TrainingSession = updateRoute(sectionId, routeId, nowElapsedSeconds) { route ->
    route.copy(media = route.media.filterNot { it.id == mediaId })
}
