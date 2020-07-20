import React, {FC, useState} from 'react'
import {RouteComponentProps} from "react-router"
import {IdiomProps, idiomToProps} from "../../../store/appStore"
import './Project.css'
import {connect} from "react-redux"
import {Collapse} from "@material-ui/core";

interface IProps extends RouteComponentProps<any>, IdiomProps {
}

const Project: FC<IProps> = (props) => {

    const [collapse, setCollapse] = useState<boolean[]>([false, false])

    const web = () => {
        window.open('https://geotrails.oa.r.appspot.com/', '_blank')
    }

    const android = () => {

    }

    const toggle = (index: number) => {
        let tmp : boolean[] = collapse
        tmp[index] = !tmp[index]
        setCollapse(tmp)
    }

    return (
        <div className='project-wrapper'>
            <h2 className='h3-proj-wrapper'>{props.idiom.home.project}</h2>
            <p className='details-wrapper'>{props.idiom.home.projectDetails}</p>
            <h2 className='h3-proj-wrapper'>{props.idiom.home.website}</h2>
            <img onClick={web} className='img-wrapper' src={require('../../../assets/Screenshot-web-1.png')}/>
            <h5 onClick={() => toggle(0)} className='h5-proj-wrapper'>{props.idiom.home.demo}</h5>
            <Collapse in={collapse[0]}>
                oi
            </Collapse>
            <h2 className='h3-proj-wrapper'>{props.idiom.home.androidApp}</h2>
            <div className='imgs-flex-wrapper'>
                <img onClick={android} src={require('../../../assets/Screenshot-mobile-1.png')}/>
                <img onClick={android} src={require('../../../assets/Screenshot-mobile-2.png')}/>
                <img onClick={android} src={require('../../../assets/Screenshot-mobile-3.png')}/>
            </div>
            <h5 onClick={() => toggle(1)} className='h5-proj-wrapper'>{props.idiom.home.demo}</h5>
            <Collapse in={collapse[1]}>
                oi
            </Collapse>
        </div>
    )
}

export default connect(idiomToProps)(Project)
  