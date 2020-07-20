import React, {FC} from 'react'
import {RouteComponentProps} from "react-router"
import {IdiomProps, idiomToProps} from "../../../store/appStore"
import './Project.css'
import {connect} from "react-redux"

interface IProps extends RouteComponentProps<any>, IdiomProps {
}

const Project: FC<IProps> = (props) => {
    return (
        <div className='project-wrapper'>
            <h3 className='h3-proj-wrapper'>{props.idiom.home.project}</h3>
        </div>
    )
}

export default connect(idiomToProps)(Project)
  