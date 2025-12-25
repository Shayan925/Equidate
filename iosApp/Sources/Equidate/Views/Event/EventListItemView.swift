//
//  EventListItemView.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-09-20.
//

import Foundation
import SwiftUI
import Shared

struct EventListItemView: View {
    let event: Event
    
    private var color: Color {
        switch event.eventType {
        case .company: .orange
        case .personal: .blue
        }
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack(alignment: .firstTextBaseline) {
                Text(event.labelTitle)
                    .font(.headline)
                    .lineLimit(1)
                Spacer()
                Text(event.formattedDate)
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
            }

            if !event.labelDescription.isEmpty {
                Text(event.labelDescription)
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
                    .lineLimit(2)
            }

            HStack(spacing: 8) {
                BadgeItem(text: event.ticker, color: .gray)
                BadgeItem(text: event.eventType.title, color: color)
                Spacer()
                Text(event.relativeDate)
                    .font(.footnote)
                    .foregroundStyle(.secondary)
            }
        }
        .padding()
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .fill(.ultraThinMaterial)
                .shadow(radius: 0.5)
        )
        .contentShape(Rectangle())
    }
}
