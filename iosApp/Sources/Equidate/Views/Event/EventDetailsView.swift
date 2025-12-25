//
//  EventDetailsView.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-09-20.
//

import Foundation
import SwiftUI
import Shared

struct EventDetailsView: View {
    @Environment(\.dismiss) private var dismiss
    
    @Bindable var viewModel: ViewModelBox<EventDetailsViewModel>
    
    init(_ make: () -> EventDetailsViewModel) {
        self._viewModel = .init(wrappedValue: .init(make))
    }
    
    private var color: Color {
        switch viewModel.ref.event.eventType {
        case .company: .orange
        case .personal: .blue
        }
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                LazyVStack(alignment: .leading, spacing: 16) {
                    header
                    Divider()
                    description
                }
                .padding(.horizontal)
            }
            .navigationTitle(viewModel.ref.event.labelTitle)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                // Tools are only available for personal events
                if viewModel.ref.event.eventType == .personal {
                    ToolbarItem(placement: .topBarTrailing) {
                        toolbarMenu
                    }
                }
            }
        }
    }
}

extension EventDetailsView {
    var header: some View {
        HStack(spacing: 8) {
            badges
            Spacer()
            date
        }
    }
    
    var badges: some View {
        Group {
            BadgeItem(
                text: viewModel.ref.event.ticker,
                color: .gray
            )
            BadgeItem(
                text: viewModel.ref.event.eventType.title,
                color: color
            )
        }
    }
    
    var date: some View {
        Group {
            Text(viewModel.ref.event.formattedDate)
            Text("•")
            Text(viewModel.ref.event.relativeDate)
        }
        .foregroundStyle(.gray)
        .font(.footnote)
    }
    
    var description: some View {
        Text(viewModel.ref.event.labelDescription)
            .multilineTextAlignment(.leading)
    }
    
    var toolbarMenu: some View {
        Menu {
            deleteButton
        } label: {
            Image(systemName: "ellipsis")
        }
    }
    
    var deleteButton: some View {
        Button(role: .destructive, action: {
            viewModel.ref.onAction(action: EventDetailsViewModel.ActionDeleteEvent())
            dismiss()
        }) {
            Label("Delete", systemImage: "trash")
        }
    }
}
