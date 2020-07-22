import React, {FC, useState} from 'react'
import {IdiomProps, idiomToProps} from "../../../store/appStore"
import './Project.css'
import {connect} from "react-redux"
import {Collapse} from "@material-ui/core"
import {AiOutlineDown, AiOutlineRight} from "react-icons/all"
import ReactPlayer from "react-player"

interface IProps extends IdiomProps {
}

const Project: FC<IProps> = (props) => {

    const [collapse, setCollapse] = useState<boolean[]>([false, false])

    const web = () => {
        window.open('https://geotrails.oa.r.appspot.com/', '_blank')
    }

    const toggle = (index: number) => {
        let tmp : boolean[] = [...collapse]
        tmp[index] = !tmp[index]
        setCollapse(tmp)
    }

    return (
        <div className='project-wrapper'>
            <h1 className='h3-proj-wrapper'>{props.idiom.home.project}</h1>
            <p className='details-wrapper'>{props.idiom.home.projectDetails}</p>
            <div className='player-parent'>
                <ReactPlayer url='https://youtu.be/vEu96D5BPlA' width='55vw' height='55vh' controls/>
            </div>
            <h2 className='h3-proj-wrapper'>{props.idiom.home.website}</h2>
            <img alt='error' onClick={web} className='img-wrapper' src={require('../../../assets/Screenshot-web-1.png')}/>
            <h4 onClick={() => toggle(0)} className='h5-proj-wrapper'>
                {collapse[0] ? <AiOutlineDown/> : <AiOutlineRight/>}
                <span>{props.idiom.home.demo}</span>
            </h4>
            <Collapse in={collapse[0]}>
                <div className='player-parent'>
                    <ReactPlayer url='https://www.youtube.com/watch?v=NpEaa2P7qZI' width='55vw' height='55vh' controls/>
                </div>
            </Collapse>
            <h2 className='h3-proj-wrapper'>{props.idiom.home.androidApp}</h2>
            <div className='imgs-flex-wrapper'>
                <img alt='error' src={require('../../../assets/Screenshot-mobile-1.png')}/>
                <img alt='error' src={require('../../../assets/Screenshot-mobile-2.png')}/>
                <img alt='error' src={require('../../../assets/Screenshot-mobile-3.png')}/>
            </div>
            <h4 className='h5-proj-wrapper' style={{cursor: 'default'}}>{props.idiom.home.downloadApp}</h4>
            <div className='qr-code-wrapper'>
                <img alt='error' src={require('./../../../assets/qrcode.jpg')}/>
            </div>
            <h4 onClick={() => toggle(1)} className='h5-proj-wrapper'>
                {collapse[1] ? <AiOutlineDown/> : <AiOutlineRight/>}
                {props.idiom.home.demo}
            </h4>
            <Collapse in={collapse[1]}>
                <div className='player-parent'>
                    <ReactPlayer url='https://www.youtube.com/watch?v=NpEaa2P7qZI' width='55vw' height='55vh' controls/>
                </div>
            </Collapse>
        </div>
    )
}

export default connect(idiomToProps)(Project)
  