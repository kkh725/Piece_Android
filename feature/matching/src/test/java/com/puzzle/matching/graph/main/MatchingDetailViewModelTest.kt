package com.puzzle.matching.graph.main

import com.puzzle.common.event.EventHelper
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.model.timer.Timer
import com.puzzle.domain.repository.ErrorRepository
import com.puzzle.navigation.NavigationHelper
import com.puzzle.testing.domain.repository.FakeErrorRepository
import com.puzzle.testing.domain.repository.FakeMatchingRepository
import com.puzzle.testing.domain.repository.FakeUserRepository
import org.junit.jupiter.api.BeforeEach

class MatchingDetailViewModelTest {
    private lateinit var matchingViewModel: MatchingViewModel
    private lateinit var matchingRepository: FakeMatchingRepository
    private lateinit var userRepository: FakeUserRepository
    private lateinit var errorRepository: ErrorRepository
    private lateinit var timer: Timer
    private lateinit var errorHelper: ErrorHelper
    private lateinit var eventHelper: EventHelper
    private lateinit var navigationHelper: NavigationHelper

    @BeforeEach
    fun setUp() {
        matchingRepository = FakeMatchingRepository()
        userRepository = FakeUserRepository()
        eventHelper = EventHelper()
        errorRepository = FakeErrorRepository()
        errorHelper = ErrorHelper(errorRepository)
        navigationHelper = NavigationHelper()
    }
}
