/*
 * Copyright 2023 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package controllers.actions

import models.MovementReferenceNumber
import models.requests.{DataRequest, IdentifierRequest, OptionalDataRequest}
import pages.sections.Section
import play.api.libs.json.JsObject
import play.api.mvc.{ActionBuilder, AnyContent, Call, DefaultActionBuilder}

import javax.inject.Inject

class Actions @Inject() (
    defaultActionBuilder: DefaultActionBuilder,
    identifierAction: IdentifierAction,
    dataRetrievalActionProvider: DataRetrievalActionProvider,
    dataRequiredAction: DataRequiredActionProvider,
    indexRequiredAction: IndexRequiredActionProvider,
    lockAction: LockActionProvider
) {

  def identify(): ActionBuilder[IdentifierRequest, AnyContent] =
    defaultActionBuilder.andThen(identifierAction)

  def getData(mrn: MovementReferenceNumber): ActionBuilder[OptionalDataRequest, AnyContent] =
    identify().andThen(dataRetrievalActionProvider(mrn))

  def requireData(mrn: MovementReferenceNumber): ActionBuilder[DataRequest, AnyContent] =
    getData(mrn).andThen(dataRequiredAction(mrn, ignoreSubmissionStatus = false)).andThen(lockAction())

  def requireDataNoLock(mrn: MovementReferenceNumber): ActionBuilder[DataRequest, AnyContent] =
    getData(mrn).andThen(dataRequiredAction(mrn, ignoreSubmissionStatus = true))

  def requireIndex(
      mrn: MovementReferenceNumber,
      section: Section[JsObject],
      addAnother: => Call
  ): ActionBuilder[DataRequest, AnyContent] =
    requireData(mrn).andThen(indexRequiredAction(section, addAnother))

}
