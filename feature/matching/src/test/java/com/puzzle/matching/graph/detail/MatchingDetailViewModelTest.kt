package com.puzzle.matching.graph.detail

import com.puzzle.common.event.EventHelper
import com.puzzle.domain.model.error.ErrorHelper
import com.puzzle.domain.repository.ErrorRepository
import com.puzzle.domain.repository.MatchingRepository
import com.puzzle.navigation.NavigationHelper

class MatchingDetailViewModelTest {
    private lateinit var matchingDetailViewModel: MatchingDetailViewModel
    private lateinit var matchingRepository: MatchingRepository
    private lateinit var navigationHelper: NavigationHelper
    private lateinit var eventHelper: EventHelper
    private lateinit var errorHelper: ErrorHelper
    private lateinit var errorRepository: ErrorRepository
}
