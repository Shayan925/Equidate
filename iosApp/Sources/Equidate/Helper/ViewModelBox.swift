//
//  ViewModelBox.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-11-10.
//

import Foundation
import Shared

// This is needed to bind KMP view models to SwiftUI concurrency models for UI updates. It's janky :)
@Observable
final class ViewModelBox<ViewModel: BaseViewModel> {
    var ref: ViewModel
    
    init(_ make: () -> ViewModel) {
        self.ref = make()
    }
}
