package com.singlydevs.singly.ui.screeens.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.singlydevs.singly.R
import com.singlydevs.singly.viewmodels.RecommendationFilter

@Composable
fun FilterBottomSheetContent(
    selectedFilter: RecommendationFilter,
    onFilterSelected: (RecommendationFilter) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp)
    ) {
        // Заголовок
        Text(
            text = stringResource(R.string.recomendations),
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
        )

        Text(
            text = stringResource(R.string.whatToShow),
            color = Color.Gray,
            fontSize = 14.sp,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Варианты
        FilterOption(
            title = stringResource(R.string.all),
            isSelected = selectedFilter == RecommendationFilter.ALL,
            onClick = { onFilterSelected(RecommendationFilter.ALL) }
        )
        FilterOption(
            title = stringResource(R.string.onlyNewArtists),
            isSelected = selectedFilter == RecommendationFilter.ONLY_NEW_ARTISTS,
            onClick = { onFilterSelected(RecommendationFilter.ONLY_NEW_ARTISTS) }
        )
        FilterOption(
            title = stringResource(R.string.onlyNewTracks),
            isSelected = selectedFilter == RecommendationFilter.ONLY_NEW_TRACKS,
            onClick = { onFilterSelected(RecommendationFilter.ONLY_NEW_TRACKS) }
        )
    }
}

@Composable
private fun FilterOption(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontSize = 18.sp
        )

        if (isSelected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}