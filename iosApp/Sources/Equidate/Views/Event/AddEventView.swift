//
//  AddEventView.swift
//  Equidate
//

import Foundation
import SwiftUI
import Shared

struct AddEventView: View {
    @Environment(\.dismiss) private var dismiss

    @Bindable var viewModel: ViewModelBox<AddEventViewModel>
    @FocusState private var isFocused: Bool

    @State private var watchlist: [Stock] = []
    @State private var stock: Stock?
    @State private var title: String = ""
    @State private var description: String = ""
    @State private var selectedDate: Date

    init(_ make: () -> AddEventViewModel, date: Date, stock: Stock? = nil) {
        self._viewModel = .init(wrappedValue: .init(make))
        self._stock = .init(initialValue: stock)
        self._selectedDate = .init(initialValue: date)
        self._watchlist = .init(initialValue: viewModel.ref.watchlist.value)
    }

    private var isValid: Bool {
        guard let _ = stock else { return false }
        return !title.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty &&
               !description.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
    }

    var body: some View {
        NavigationStack {
            Form {
                // Title
                Section {
                    TextField("Title", text: $title)
                        .focused($isFocused)
                        .onAppear {
                            DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
                                isFocused = true
                            }
                        }
                } header: {
                    Label("Title", systemImage: "textformat")
                }

                // Stock Picker
                Section {
                    Picker(selection: $stock) {
                        Text("None").tag(nil as Stock?)

                        ForEach(watchlist) { item in
                            HStack(spacing: 8) {
                                StockLogo(stock: item)
                                    .frame(width: 24, height: 24)
                                    .clipShape(RoundedRectangle(cornerRadius: 6, style: .continuous))
                                Text(item.ticker)
                                    .fontWeight(.semibold)
                                Text(item.labelName)
                                    .foregroundStyle(.secondary)
                            }
                            .tag(Optional(item))
                        }
                    } label: {
                        Label("Stock", systemImage: "chart.bar.doc.horizontal")
                    }
                    .pickerStyle(.navigationLink)
                }

                // Date
                Section {
                    DatePicker(
                        "Date",
                        selection: $selectedDate,
                        displayedComponents: [.date]
                    )
                    .datePickerStyle(.compact)
                } header: {
                    Label("Date", systemImage: "calendar")
                }

                // Description (multiline)
                Section {
                    TextField("Notes", text: $description, axis: .vertical)
                        .lineLimit(3...8)
                } header: {
                    Label("Description", systemImage: "note.text")
                }
            }
            .collect(flow: viewModel.ref.watchlist, into: $watchlist)
            .navigationTitle("New Personal Event")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarLeading) {
                    Button("Cancel") { dismiss() }
                }
                ToolbarItem(placement: .topBarTrailing) {
                    Button {
                        guard let chosen = stock else { return }
                        viewModel.ref.onAction(
                            action: AddEventViewModel.ActionAddEvent(
                                title: title,
                                stock: chosen,
                                date: selectedDate.toKotlinLocalDate(),
                                notes: description
                            )
                        )
                        dismiss()
                    } label: {
                        Label("Add", systemImage: "plus.circle")
                    }
                    .disabled(!isValid)
                }
            }
        }
    }
}
